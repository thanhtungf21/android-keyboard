package dev.luma.keyboard

import dev.luma.keyboard.engine.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.text.Normalizer
import java.util.Random
import kotlin.math.pow

/**
 * Research harness for the smart-touch formula (run with env LUMA_TOUCH_RESEARCH=1).
 * Frequency-weighted words from the bundled lexicons, typed as raw keys (Telex for Vietnamese) with seeded Gaussian
 * touch noise on an iPhone-proportioned grid; context = keys decoded so far (closed loop). Tunes on one seed, reports another.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class TouchFormulaResearchTest {
    data class Noise(val name: String,val sx: Double,val sy: Double,val oy: Double=0.0)
    data class Score(var taps: Int=0,var fixed: Int=0,var adaptive: Int=0,var words: Int=0,var fixedWords: Int=0,var adaptiveWords: Int=0,var harmed: Int=0,var rescued: Int=0) {
        val keyRate get()=adaptive*100.0/taps
        val fixedRate get()=fixed*100.0/taps
        val wordRate get()=adaptiveWords*100.0/words
        val fixedWordRate get()=fixedWords*100.0/words
    }
    companion object {
        val noises=listOf(Noise("low",.20,.14),Noise("mid",.28,.18),Noise("high",.36,.24),Noise("thumb-low",.28,.18,.12))
        fun telex(word: String): String? {
            val tones=mapOf('́' to 's','̀' to 'f','̉' to 'r','̃' to 'x','̣' to 'j')
            val out=StringBuilder();var tone: Char?=null
            for(c in Normalizer.normalize(word.lowercase(),Normalizer.Form.NFD)) when {
                c in tones -> tone=tones[c]
                c=='̂' -> out.append(out.lastOrNull() ?: return null)
                c=='̆' || c=='̛' -> out.append('w')
                c=='đ' -> out.append("dd")
                c in 'a'..'z' -> out.append(c)
                else -> return null
            }
            tone?.let(out::append)
            return out.toString()
        }
    }
    private fun lexicon(language: InputLanguage)=RuntimeEnvironment.getApplication().assets.open("glide/${language.glideTag}.tsv").bufferedReader().useLines {ls->ls.take(20000).mapNotNull {line->val p=line.split('\t');p.getOrNull(1)?.toFloatOrNull()?.let {LexiconWord(p[0],it)}}.toList()}
    private fun keys(language: InputLanguage)=language.letterRows.flatMapIndexed {row,letters->letters.mapIndexed {i,c->val x=when(row){0->i.toFloat();1->i+.5f;else->i+1.5f};TouchKey(c,x,row*1.35f,x+1,(row+1)*1.35f)}}
    /** (raw keys, rendered word) sampled by token frequency. */
    private fun corpus(language: InputLanguage,words: List<LexiconWord>,count: Int,seed: Long): List<Pair<String,String>> {
        val usable=words.mapNotNull { w ->
            val word=w.text.lowercase()
            val raw=if(language.vietnamese)telex(word) else word.takeIf { it.all { c -> c in 'a'..'z' } }
            raw?.takeIf { it.isNotEmpty() && (!language.vietnamese || VietnameseComposer.render(it,language)==word) }?.let { Triple(it,word,10.0.pow(w.frequency.toDouble().coerceIn(0.0,8.0))) }
        }
        val cumulative=DoubleArray(usable.size);var sum=0.0
        usable.forEachIndexed { i,u -> sum+=u.third;cumulative[i]=sum }
        val random=Random(seed)
        return List(count) { val r=random.nextDouble()*sum;val i=cumulative.indexOfFirst { it>=r }.coerceAtLeast(0);usable[i].first to usable[i].second }
    }
    private fun run(language: InputLanguage,model: NextKeyModel,keys: List<TouchKey>,corpus: List<Pair<String,String>>,noise: Noise,params: TouchParams,wordStart: Boolean,seed: Long,cache: HashMap<String,Map<Char,Double>>): Score {
        val decoder=TouchDecoder(keys,params);val byLetter=keys.associateBy {it.letter};val random=Random(seed);val s=Score()
        for((target,word) in corpus) {
            var fixedRaw="";var adaptiveRaw=""
            for(c in target) {
                val k=byLetter[c] ?: continue
                val x=(k.x+random.nextGaussian()*noise.sx*k.width).toFloat();val y=(k.y+(noise.oy+random.nextGaussian()*noise.sy)*k.height).toFloat()
                val fixed=keys.firstOrNull {x>=it.left && x<it.right && y>=it.top && y<it.bottom}?.letter ?: '#'
                val priors=if(adaptiveRaw.isEmpty() && !wordStart)emptyMap() else cache.getOrPut(adaptiveRaw){model.predict(adaptiveRaw,language)}
                val adaptive=if(fixed=='#')'#' else decoder.resolve(x,y,fixed,priors)
                s.taps++;if(fixed!=c)s.fixed++;if(adaptive!=c)s.adaptive++
                if(adaptive!=fixed){if(adaptive==c)s.rescued++;if(fixed==c)s.harmed++}
                fixedRaw+=fixed;adaptiveRaw+=adaptive
            }
            fun rendered(raw: String)=if(language.vietnamese)VietnameseComposer.render(raw,language)else raw
            s.words++;if(rendered(fixedRaw)!=word)s.fixedWords++;if(rendered(adaptiveRaw)!=word)s.adaptiveWords++
        }
        return s
    }
    @Test fun gridSearch() {
        assumeTrue(System.getenv("LUMA_TOUCH_RESEARCH")!=null)
        val out=StringBuilder()
        val languages=listOf(InputLanguage.TELEX,InputLanguage.ENGLISH)
        val setups=languages.associateWith { val w=lexicon(it);Triple(NextKeyModel(w),keys(it),w) }
        val train=setups.mapValues { (l,s) -> corpus(l,s.third,1500,11) }
        val test=setups.mapValues { (l,s) -> corpus(l,s.third,4000,29) }
        val caches=languages.associateWith { HashMap<String,Map<Char,Double>>() }
        fun evaluate(params: TouchParams,wordStart: Boolean,data: Map<InputLanguage,List<Pair<String,String>>>,seed: Long,noises: List<Noise>)=
            languages.flatMap { l -> noises.map { n -> Triple(l,n,run(l,setups.getValue(l).first,setups.getValue(l).second,data.getValue(l),n,params,wordStart,seed,caches.getValue(l))) } }
        // Objective per language: mean key error over low/mid/thumb noise + 0.5 × harm rate (a correct tap turned wrong is worse than a miss).
        val all=noises.filter { it.name!="high" }
        fun objective(l: InputLanguage,p: TouchParams)=all.map { n ->
            val s=run(l,setups.getValue(l).first,setups.getValue(l).second,train.getValue(l),n,p,true,101,caches.getValue(l))
            s.keyRate+.5*s.harmed*100.0/s.taps }.average()
        val best=HashMap<InputLanguage,TouchParams>()
        for(l in languages) {
            val ranked=ArrayList<Pair<TouchParams,Double>>()
            for(anchor in listOf(.20f,.25f,.30f))for(lambda in listOf(.38,.5,.6,.8))for(sig in listOf(.40 to .38,.34 to .32))for(grow in listOf(.18f to .12f,.30f to .20f))for(margin in listOf(.10,.25))
                TouchParams(anchor,sig.first,sig.second,lambda,.025,margin,grow.first,grow.second,1.5).let { ranked+=it to objective(l,it) }
            ranked.sortBy { it.second }
            out.appendLine("$l top 5 (train objective; current=%.3f):".format(objective(l,TouchParams())))
            ranked.take(5).forEach { out.appendLine("  %.3f  %s".format(it.second,it.first)) }
            best[l]=ranked.first().first
        }
        out.appendLine();out.appendLine("Held-out (corpus seed 29, noise seed 301):")
        for(l in languages) for((name,params,start) in listOf(Triple("current",TouchParams(),false),Triple("current+start",TouchParams(),true),Triple("tuned",best.getValue(l),true))) {
            out.appendLine("== $l $name $params")
            noises.forEach { n -> val s=run(l,setups.getValue(l).first,setups.getValue(l).second,test.getValue(l),n,params,start,301,caches.getValue(l))
                out.appendLine("  %-9s key %.2f%% → %.2f%%  word %.2f%% → %.2f%%  rescued %d harmed %d".format(n.name,s.fixedRate,s.keyRate,s.fixedWordRate,s.wordRate,s.rescued,s.harmed)) }
        }
        val file=File("build/reports/touch-formula-research.txt");file.parentFile?.mkdirs();file.writeText(out.toString());println(out)
    }

    /**
     * Ideas taken from the names of Gboard's public phenotype flags (values seen in Gboard_Pro's baseline catalog):
     * - key_gaussian_height_multiplier 0.7: vertical spread narrower than horizontal (σy·h = 0.7·σx·w → σy≈0.21 on this grid).
     * - min_lm_score_for_best_key_consideration 0.005: a neighbour needs an absolute next-key probability floor.
     * Tuned on the train corpus, reported on the held-out corpus. Vietnamese (Telex) is the target; English is shown for reference.
     */
    @Test fun gboardIdeas() {
        assumeTrue(System.getenv("LUMA_TOUCH_RESEARCH")!=null)
        val out=StringBuilder()
        for(l in listOf(InputLanguage.TELEX,InputLanguage.ENGLISH)) {
            val words=lexicon(l);val model=NextKeyModel(words);val grid=keys(l);val cache=HashMap<String,Map<Char,Double>>()
            val train=corpus(l,words,1500,11);val test=corpus(l,words,4000,29)
            val base=TouchParams.forLanguage(l)
            val scored=noises.filter { it.name!="high" }
            fun objective(p: TouchParams)=scored.map { n -> val s=run(l,model,grid,train,n,p,true,101,cache);s.keyRate+.5*s.harmed*100.0/s.taps }.average()
            val variants=ArrayList<Pair<String,TouchParams>>()
            for(sy in listOf(base.sigmaY,.30,.24,.21))for(floor in listOf(0.0,.005,.01,.02))for(lambda in listOf(base.lambda,base.lambda+.12))
                variants+="σy=$sy minPrior=$floor λ=$lambda" to base.copy(sigmaY=sy,minPrior=floor,lambda=lambda)
            val ranked=variants.map { Triple(it.first,it.second,objective(it.second)) }.sortedBy { it.third }
            out.appendLine("== $l train objective (lower is better); baseline=%.3f".format(objective(base)))
            ranked.take(8).forEach { out.appendLine("  %.3f  %s".format(it.third,it.first)) }
            fun bestWhere(filter: (TouchParams)->Boolean)=ranked.first { filter(it.second) }
            val picks=listOf(
                Triple("baseline",base,"current"),
                bestWhere { it.minPrior==0.0 && it.lambda==base.lambda }.let { Triple("σy only",it.second,it.first) },
                bestWhere { it.sigmaY==base.sigmaY && it.lambda==base.lambda }.let { Triple("minPrior only",it.second,it.first) },
                ranked.first().let { Triple("best combined",it.second,it.first) })
            out.appendLine("-- $l held-out (corpus seed 29, noise seed 301)")
            for((name,params,label) in picks) {
                out.appendLine("  [$name] $label")
                noises.forEach { n -> val s=run(l,model,grid,test,n,params,true,301,cache)
                    out.appendLine("    %-9s key %.2f%% → %.2f%%  word %.2f%% → %.2f%%  rescued %d harmed %d".format(n.name,s.fixedRate,s.keyRate,s.fixedWordRate,s.wordRate,s.rescued,s.harmed)) }
            }
            out.appendLine()
        }
        val file=File("build/reports/touch-gboard-ideas.txt");file.parentFile?.mkdirs();file.writeText(out.toString());println(out)
    }
}

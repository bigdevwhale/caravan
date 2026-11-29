package app.caravan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.caravan.container
import app.caravan.data.State
import app.caravan.domain.Contracts
import app.caravan.domain.Curios
import app.caravan.domain.Encounters
import app.caravan.domain.Events
import app.caravan.domain.Folk
import app.caravan.domain.Goods
import app.caravan.domain.Market
import app.caravan.domain.Merchants
import app.caravan.domain.Shops
import app.caravan.domain.fmt
import app.caravan.domain.tr
import kotlinx.coroutines.launch

/** A merchant: their words, the current request and its progress. */
@Composable
fun MerchantSheet(s: State, id: String, onDismiss: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    val m = Merchants.byId[id] ?: return onDismiss()
    LaunchedEffect(id) { if (Merchants.met(s, m)) c.game.talk(id) }
    val step = Merchants.step(s, m)
    val friend = Merchants.friend(s, m)
    val sworn = Merchants.sworn(s, m)
    // the chapter in hand: the four requests to friendship, then the four to the vow
    val second = friend
    val chapter = if (second) m.trials else m.steps
    val at = if (second) step - m.steps.size else step
    Sheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pic(m.pic, Modifier.size(96.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(m.name, style = T.title)
                Text(m.role.replaceFirstChar { it.uppercase() } + " · " + m.kind.title.lowercase(), style = T.small)
                Spacer(Modifier.height(6.dp))
                Text("«" + (if (sworn) m.vow else if (friend) m.bye else m.hello) + "»", style = T.body.copy(fontStyle = FontStyle.Italic))
            }
        }
        Ornament()
        if (!Merchants.met(s, m)) {
            Text(tr("Встретите, когда побываете в квартале вида «${m.kind.ru}».", "You'll meet them in a «${m.kind.en}» quarter."), style = T.body)
            return@Sheet
        }
        // the chain: four lozenges, done ones filled
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            chapter.indices.forEach { i ->
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(3.dp)).background(if (i < at) C.gold else C.line))
            }
            Spacer(Modifier.width(6.dp))
            Text(when {
                sworn -> tr("побратим", "a sworn friend")
                second -> tr("друг · испытание ${at + 1} из ${chapter.size}", "a friend · trial ${at + 1} of ${chapter.size}")
                else -> tr("просьба ${step + 1} из ${m.steps.size}", "request ${step + 1} of ${m.steps.size}")
            }, style = T.smallB)
        }
        Spacer(Modifier.height(10.dp))
        if (friend) Text(tr("В кварталах вида «${m.kind.ru}» для вас лишний товар каждого вида и цена на 10% ниже.",
            "«${m.kind.en}» quarters keep one more of each good for you, 10% cheaper."), style = T.body)
        if (sworn) {
            Text(tr("Побратим: товары кварталов «${m.kind.ru}» продаются на 10% дороже везде.",
                "Sworn friend: goods of «${m.kind.en}» quarters sell 10% dearer everywhere."), style = T.body.copy(color = C.ok), modifier = Modifier.padding(top = 6.dp))
            return@Sheet
        }
        if (second) {
            Text(tr("Вторая глава: четыре испытания дружбы. В конце – побратимство: товары этого вида будут продаваться на 10% дороже везде.",
                "The second chapter: four trials of friendship. At the end you become sworn friends: goods of this kind will sell 10% dearer everywhere."), style = T.small, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
        }
        val st = Merchants.current(s, m) ?: return@Sheet
        val (a, b) = Merchants.progress(s, m)
        Text(st.text, style = T.bodyB)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(C.paper2).padding(10.dp)) {
            Text(tr("Как выполнить", "How to do it"), style = T.smallB.copy(color = C.acc))
            Text(Merchants.how(s, st), style = T.small.copy(color = C.ink))
            Text(tr("Считаются только сделки и поездки после разговора с купцом.", "Only deals and rides after talking to the merchant count."), style = T.tiny, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        Meter(a.toFloat() / b)
        Text("${minOf(a, b)} / $b · " + tr("награда ${st.gold} монет и ${st.renown} славы", "reward ${st.gold} coins and ${st.renown} renown") +
            (if (step == m.steps.lastIndex) tr(" + диковина", " + a curio") else if (step == m.chain.lastIndex) tr(" + побратимство", " + the vow") else ""), style = T.small)
        Spacer(Modifier.height(12.dp))
        Btn(if (a >= b) tr("Отдать заказ", "Hand it over") else tr("Принято – в путь", "Got it – off I go"), Modifier.fillMaxWidth(), enabled = true) {
            if (a >= b) scope.launch { c.game.claimMerchant(id) } else onDismiss()
        }
    }
}

/** All eight merchants, met or not. */
@Composable
fun MerchantsSheet(s: State, onOpen: (String) -> Unit, onDismiss: () -> Unit) {
    Sheet(onDismiss) {
        Title(tr("Купцы города", "The city's merchants"), tr("По одному в каждом виде квартала", "One in each kind of quarter"))
        Spacer(Modifier.height(8.dp))
        Merchants.all.forEach { m ->
            val met = Merchants.met(s, m)
            GoodRow(m.pic, if (met) m.name + " · " + m.role else "?", when {
                !met -> tr("ждёт в квартале вида «${m.kind.ru}»", "waits in a «${m.kind.en}» quarter")
                Merchants.sworn(s, m) -> tr("побратим – товары этого вида дороже везде", "a sworn friend – goods of this kind sell dearer everywhere")
                Merchants.ready(s, m) -> tr("заказ готов – отдайте!", "the order is ready – hand it over!")
                Merchants.friend(s, m) -> tr("друг · испытание ${Merchants.step(s, m) - m.steps.size + 1} из ${m.trials.size}", "a friend · trial ${Merchants.step(s, m) - m.steps.size + 1} of ${m.trials.size}")
                else -> tr("просьба ${Merchants.step(s, m) + 1} из ${m.steps.size}", "request ${Merchants.step(s, m) + 1} of ${m.steps.size}")
            }, Modifier.clickable { onOpen(m.id) }) {
                if (Merchants.ready(s, m)) Text("!", style = T.title.copy(color = C.acc))
            }
        }
    }
}

/** Guild contracts: today's offers and the ones taken. */
@Composable
fun ContractsSheet(s: State, onDismiss: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    Sheet(onDismiss) {
        Title(tr("Контракты гильдии", "Guild contracts"), tr("Залог возвращается с наградой, если успеете к сроку. Опоздаете – залог пропадёт.", "The deposit comes back with the reward if you're in time. Late – the deposit is lost."))
        Spacer(Modifier.height(8.dp))
        val taken = s.contracts.filter { it.taken }
        var open by remember { mutableStateOf<Long?>(null) }
        if (taken.isNotEmpty()) Text(tr("Взятые", "Taken"), style = T.h3)
        taken.forEach { k ->
            val g = Goods[k.good]
            val p = Contracts.progress(s, k)
            GoodRow(g.pic, tr("${k.n} × ${g.ru} → «${k.where.ru}»", "${k.n} × ${g.en} → «${k.where.en}»"),
                tr("сдано $p из ${k.n} · до ", "delivered $p of ${k.n} · until ") + app.caravan.domain.fmtDay(app.caravan.domain.dayOf(k.until)),
                Modifier.clickable { open = if (open == k.id) null else k.id }, lines = 4) {
                if (p >= k.n) Btn("+" + fmt(k.deposit + k.reward), small = true) { scope.launch { c.game.claimContract(k.id) } }
            }
            if (open == k.id) ContractHow(s, k, taken = true)
        }
        Ornament()
        Text(tr("Предложения на сегодня", "Today's offers"), style = T.h3)
        Contracts.offers(s).forEach { k ->
            val g = Goods[k.good]
            GoodRow(g.pic, tr("${k.n} × ${g.ru} → «${k.where.ru}»", "${k.n} × ${g.en} → «${k.where.en}»"),
                tr("залог ${k.deposit} · награда ${k.reward} · 2 дня", "deposit ${k.deposit} · reward ${k.reward} · 2 days"),
                Modifier.clickable { open = if (open == k.id) null else k.id }, lines = 4) {
                Btn(tr("Взять", "Take"), small = true, enabled = s.gold >= k.deposit && taken.size < 3) { scope.launch { c.game.takeContract(k) } }
            }
            if (open == k.id) ContractHow(s, k, taken = false)
        }
        if (taken.size >= 3) Text(tr("Больше трёх контрактов сразу гильдия не даёт.", "The guild gives no more than three at once."), style = T.small)
        Text(tr("Тапните контракт – что нужно сделать.", "Tap a contract to see what to do."), style = T.tiny, modifier = Modifier.padding(top = 4.dp))
    }
}

/** A contract in plain words: where to buy, where to sell, by when, and what comes back. */
@Composable
private fun ContractHow(s: State, k: app.caravan.domain.Contract, taken: Boolean) {
    val g = Goods[k.good]
    val here = s.quarters[s.here]
    fun nearest(kind: app.caravan.domain.Kind?) = s.quarters.values.filter { it.kind == kind }
        .minByOrNull { q -> here?.let { app.caravan.trip.Geo.distance(it.lat, it.lon, q.lat, q.lon) } ?: 0.0 }
    val buyAt = nearest(g.kind)
    val sellAt = nearest(k.where)
    val gk = g.kind
    val buy = if (gk == null) tr("Добудьте ${k.n} × ${g.ru.lowercase()}.", "Get ${k.n} × ${g.en.lowercase()}.")
        else tr("1. Купите ${k.n} × ${g.ru.lowercase()} – его продают в кварталах вида «${gk.ru}»", "1. Buy ${k.n} × ${g.en.lowercase()} – it is sold in «${gk.en}» quarters") +
            (buyAt?.let { tr(", ближе всего – ${it.ru}", ", nearest: ${it.en}") } ?: tr(" (такой вы ещё не нашли)", " (you haven't found one yet)")) + "."
    val sell = tr("2. Отвезите и продайте их в любом квартале вида «${k.where.ru}»", "2. Carry them to any «${k.where.en}» quarter and sell them there") +
        (sellAt?.let { tr(", например в ${it.ru}", ", for example ${it.en}") } ?: tr(" (такой вы ещё не нашли)", " (you haven't found one yet)")) +
        tr(" до ${app.caravan.domain.fmtDay(app.caravan.domain.dayOf(k.until))}, конца дня.", " by the end of ${app.caravan.domain.fmtDay(app.caravan.domain.dayOf(k.until))}.")
    val money = tr("3. Залог ${k.deposit} вернётся вместе с наградой ${k.reward}. Не успеете – залог пропадёт.", "3. The ${k.deposit} deposit comes back with a ${k.reward} reward. Too late – the deposit is lost.")
    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp)).background(C.paper2).padding(10.dp)) {
        Text(tr("Как выполнить", "How to do it"), style = T.smallB.copy(color = C.acc))
        Text(buy, style = T.small.copy(color = C.ink))
        Text(sell, style = T.small.copy(color = C.ink))
        Text(money, style = T.small.copy(color = C.ink))
        if (taken) Text(tr("Считаются продажи после того, как вы взяли контракт.", "Only sales after you took the contract count."), style = T.tiny, modifier = Modifier.padding(top = 4.dp))
    }
}

/** The book of curios: 60 cells by kind of road, found ones in colour. */
@Composable
fun CuriosSheet(s: State, onDismiss: () -> Unit) {
    var pick by remember { mutableStateOf<Curios.Curio?>(null) }
    Sheet(onDismiss) {
        Title(tr("Книга диковин", "The book of curios"), tr("Найдено ${s.curios.size} из ${Curios.all.size}", "Found ${s.curios.size} of ${Curios.all.size}"))
        pick?.let { p ->
            val has = p.id in s.curios
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp).framed(12.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pic(p.pic, Modifier.size(56.dp), alpha = if (has) 1f else 0.15f)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(if (has) p.name else "?", style = T.bodyB)
                    Text(tr("Где искать: ", "Where to look: ") + p.context.hint, style = T.small)
                }
            }
        }
        // full sets give a gift once and a lasting favour (#17)
        if (Curios.allFound(s)) Row(Modifier.fillMaxWidth().padding(top = 8.dp).framed(12.dp, fill = C.goldSoft).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic("ic_seal", Modifier.size(40.dp)); Spacer(Modifier.width(10.dp))
            Text(tr("Все шестьдесят собраны. Вы – ${Curios.keeper.lowercase()}.", "All sixty found. You are the ${Curios.keeper.lowercase()}."), style = T.bodyB)
        } else Text(tr("За полный набор – ${Curios.SET_GOLD} монет, ${Curios.SET_RENOWN} славы и подарок дороги навсегда; за все 60 – звание «${Curios.keeper}».",
            "A full set gives ${Curios.SET_GOLD} coins, ${Curios.SET_RENOWN} renown and a lasting favour of the road; all 60 – the title «${Curios.keeper}»."), style = T.small, modifier = Modifier.padding(top = 4.dp))
        Curios.CONTEXTS.forEach { ctx ->
            val full = Curios.complete(s, ctx.id)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(ctx.title + " · " + Curios.of(ctx.id).count { it.id in s.curios } + "/5", style = T.smallB)
                if (full) { Spacer(Modifier.width(6.dp)); Pic("ic_seal", Modifier.size(18.dp)) }
            }
            Text((if (full) "" else tr("набор: ", "set: ")) + Curios.perk(ctx.id), style = T.tiny.copy(color = if (full) C.ok else C.mute))
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Curios.of(ctx.id).forEach { cu ->
                    val has = cu.id in s.curios
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)).background(C.paper2)
                        .border(1.dp, if (pick == cu) C.acc else C.line, RoundedCornerShape(10.dp)).clickable { pick = cu }, contentAlignment = Alignment.Center) {
                        Pic(cu.pic, Modifier.size(48.dp), alpha = if (has) 1f else 0.12f)
                    }
                }
            }
        }
    }
}

/** The stall in the quarter you're in: open one, leave bales, take the till. */
@Composable
fun ShopSheet(s: State, onDismiss: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    val q = s.quarters[s.here] ?: return onDismiss()
    val sh = s.shops.firstOrNull { it.quarter == q.id }
    Sheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pic("bld_stall", Modifier.size(56.dp))
            Spacer(Modifier.width(10.dp))
            Title(tr("Лавка: ", "Stall: ") + q.name, tr("Торгует, пока вас нет: по тюку в 4 часа, за 90% местной цены", "Trades while you're away: a bale every 4 hours, for 90% of the local price"))
        }
        Spacer(Modifier.height(10.dp))
        if (sh == null) {
            val price = Shops.price(s)
            when {
                q.kind == null -> Text(tr("Сначала узнайте, что это за квартал.", "First learn what quarter this is."), style = T.body)
                price == null -> Text(tr("У вас уже три лавки – больше гильдия не позволяет.", "You have three stalls already – the guild allows no more."), style = T.body)
                else -> {
                    Text(tr("Лучше всего лавка в квартале, который дорого платит за ваши товары – и куда вы и так ездите.", "Best is a quarter that pays well for your goods – and one you ride to anyway."), style = T.body)
                    Spacer(Modifier.height(10.dp))
                    Btn(tr("Открыть лавку за ${fmt(price)}", "Open a stall for ${fmt(price)}"), Modifier.fillMaxWidth(), enabled = s.gold >= price) { scope.launch { c.game.openShop(q.id) } }
                }
            }
            return@Sheet
        }
        if (sh.till > 0) {
            Btn(tr("Забрать выручку: ${fmt(sh.till)}", "Take the till: ${fmt(sh.till)}"), Modifier.fillMaxWidth(), color = C.gold, ink = C.ink) { c.game.collect(q.id) }
            Spacer(Modifier.height(8.dp))
        }
        Text(tr("На прилавке ${sh.stock.size} из ${Shops.SLOTS}", "On the counter: ${sh.stock.size} of ${Shops.SLOTS}"), style = T.h3)
        sh.stock.forEach { lot -> GoodRow(Goods[lot.good].pic, Goods[lot.good].name, tr("продастся примерно за ${(Market.price(lot, q, s) * 0.9).toInt()}", "will sell for about ${(Market.price(lot, q, s) * 0.9).toInt()}")) {} }
        if (sh.stock.size < Shops.SLOTS && s.pack.isNotEmpty()) {
            Ornament()
            Text(tr("Оставить из вьюка", "Leave from the pack"), style = T.h3)
            s.pack.forEach { lot ->
                GoodRow(Goods[lot.good].pic, Goods[lot.good].name, tr("здесь ≈ ${(Market.price(lot, q, s) * 0.9).toInt()}", "here ≈ ${(Market.price(lot, q, s) * 0.9).toInt()}")) {
                    Btn(tr("На прилавок", "To counter"), small = true, color = C.teal) { c.game.stock(q.id, lot.id) }
                }
            }
        }
    }
}

/** A meeting on the road after a ride. */
@Composable
fun EncounterSheet(s: State, onDismiss: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    val e = Encounters.byId[s.encounter.substringBefore(':')]
    var result by remember { mutableStateOf<String?>(null) }
    if (e == null && result == null) return onDismiss()
    Sheet({ if (result != null) onDismiss() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pic(e?.pic ?: "ic_sign", Modifier.size(52.dp))
            Spacer(Modifier.width(10.dp))
            Title(e?.title ?: tr("В пути", "On the road"), tr("Встреча в дороге", "A meeting on the road"))
        }
        Spacer(Modifier.height(10.dp))
        val r = result
        if (r != null) {
            Text(r, style = T.body)
            Spacer(Modifier.height(12.dp))
            Btn(tr("Дальше", "Onward"), Modifier.fillMaxWidth(), onClick = onDismiss)
            return@Sheet
        }
        e ?: return@Sheet
        Text(e.text, style = T.body)
        Spacer(Modifier.height(12.dp))
        e.options.indices.forEach { i ->
            Btn(e.option(i), Modifier.fillMaxWidth().padding(vertical = 4.dp), color = if (i == 0) C.acc else C.paper2, ink = if (i == 0) C.accInk else C.ink) {
                scope.launch { result = c.game.resolve(i) }
            }
        }
    }
}

/** The week's event, as a card. */
@Composable
fun EventCard(modifier: Modifier = Modifier) {
    val e = Events.of()
    Row(modifier.fillMaxWidth().framed(12.dp, fill = C.goldSoft).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Pic(e.pic, Modifier.size(40.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(tr("Неделя: ", "This week: ") + e.title, style = T.bodyB)
            Text(e.text, style = T.small.copy(color = C.ink), textAlign = TextAlign.Start)
        }
    }
}


/** A line on how a resident's story stands. */
fun folkState(s: State, e: app.caravan.data.Errand): String = when {
    Folk.done(e) -> tr("история окончена – в книге благодарностей", "the story is done – in the book of thanks")
    Folk.ready(s, e) -> tr("можно отчитаться!", "ready to report!")
    e.since > 0 -> tr("просьба ${e.step + 1} из 3 · ", "request ${e.step + 1} of 3 · ") + Folk.progress(s, e).let { (a, b) -> "${minOf(a, b)}/$b" }
    else -> tr("ждёт с просьбой ${e.step + 1} из 3", "waits with request ${e.step + 1} of 3")
}

/** A resident (#16): their words, the current request, taking it and handing it over. */
@Composable
fun FolkSheet(s: State, quarter: String, onDismiss: () -> Unit) {
    val c = LocalContext.current.container
    val scope = rememberCoroutineScope()
    val e = Folk.at(s, quarter) ?: return onDismiss()
    val who = Folk.of(e)
    val q = s.quarters[quarter]
    Sheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pic(q?.kind?.crest ?: "crest_night", Modifier.size(72.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(who.name, style = T.title)
                Text(who.role.replaceFirstChar { it.uppercase() } + " · " + q?.name, style = T.small)
                Spacer(Modifier.height(6.dp))
                Text("«" + (if (Folk.done(e)) who.thanks else who.hello) + "»", style = T.body.copy(fontStyle = FontStyle.Italic))
            }
        }
        Ornament()
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            who.steps.indices.forEach { i -> Box(Modifier.size(14.dp).clip(RoundedCornerShape(3.dp)).background(if (i < e.step) C.gold else C.line)) }
            Spacer(Modifier.width(6.dp))
            Text(if (Folk.done(e)) tr("история окончена", "the story is done") else tr("просьба ${e.step + 1} из 3 · без срока", "request ${e.step + 1} of 3 · no deadline"), style = T.smallB)
        }
        Spacer(Modifier.height(10.dp))
        if (Folk.done(e)) {
            Text(tr("Вы помогли до конца. Житель записан в книгу благодарностей.", "You helped to the end. The resident is in the book of thanks."), style = T.body)
            return@Sheet
        }
        val i = e.step
        if (e.since == 0L) {
            // not taken yet: the request is told only roughly, its quarter is picked on taking
            Text(Folk.text(s, e), style = T.bodyB)
            Spacer(Modifier.height(8.dp))
            Text(tr("Награда: ${Folk.gold[i]} монет и ${Folk.renown[i]} славы", "Reward: ${Folk.gold[i]} coins and ${Folk.renown[i]} renown"), style = T.small)
            Spacer(Modifier.height(12.dp))
            val full = Folk.taken(s) >= Folk.MAX_TAKEN
            Btn(tr("Взяться", "Take it on"), Modifier.fillMaxWidth(), enabled = !full) { scope.launch { c.game.takeErrand(quarter) } }
            if (full) Text(tr("Сразу можно вести не больше ${Folk.MAX_TAKEN} просьб жителей.", "You can carry at most ${Folk.MAX_TAKEN} residents' errands at once."), style = T.tiny.copy(color = C.bad))
            return@Sheet
        }
        val (a, b) = Folk.progress(s, e)
        Text(Folk.text(s, e), style = T.bodyB)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(C.paper2).padding(10.dp)) {
            Text(tr("Как выполнить", "How to do it"), style = T.smallB.copy(color = C.acc))
            Text(Folk.how(s, e), style = T.small.copy(color = C.ink))
        }
        Spacer(Modifier.height(8.dp))
        Meter(a.toFloat() / b)
        Text("${minOf(a, b)} / $b · " + tr("награда ${Folk.gold[i]} монет и ${Folk.renown[i]} славы", "reward ${Folk.gold[i]} coins and ${Folk.renown[i]} renown"), style = T.small)
        Spacer(Modifier.height(12.dp))
        val ready = Folk.ready(s, e)
        if (a >= b && !ready) Text(tr("Всё при вас – привезите сюда, в «${q?.ru}».", "You have it all – bring it here, to «${q?.en}»."), style = T.small.copy(color = C.acc))
        Btn(if (ready) tr("Отчитаться", "Report back") else tr("Принято – в путь", "Got it – off I go"), Modifier.fillMaxWidth()) {
            if (ready) scope.launch { c.game.claimErrand(quarter) } else onDismiss()
        }
    }
}

/** All residents met, and the book of thanks. */
@Composable
fun FolkListSheet(s: State, onOpen: (String) -> Unit, onDismiss: () -> Unit) {
    Sheet(onDismiss) {
        Title(tr("Жители", "Residents"), tr("Появляются в кварталах, где вы бываете часто (от ${Folk.VISITS} раз)", "They turn up in quarters you visit often (${Folk.VISITS} times or more)"))
        Spacer(Modifier.height(8.dp))
        val (done, open) = s.folk.partition { Folk.done(it) }
        open.sortedByDescending { (if (Folk.ready(s, it)) 2 else 0) + (if (it.since > 0) 1 else 0) }.forEach { e ->
            val who = Folk.of(e)
            GoodRow(Folk.pic(e), who.name + ", " + who.role + " · " + s.quarters[e.quarter]?.name, folkState(s, e), Modifier.clickable { onOpen(e.quarter) }) {
                if (Folk.ready(s, e)) Text("!", style = T.title.copy(color = C.acc))
            }
        }
        val left = Folk.all.size - s.folk.size
        if (left > 0) Text(tr("Ещё $left – в кварталах, куда вы пока заезжали редко.", "$left more – in quarters you've rarely been to yet."), style = T.small, modifier = Modifier.padding(top = 6.dp))
        if (done.isNotEmpty()) {
            Ornament()
            Text(tr("Книга благодарностей", "The book of thanks"), style = T.h3)
            done.forEach { e ->
                val who = Folk.of(e)
                GoodRow("ic_seal", who.name + " · " + s.quarters[e.quarter]?.name, "«" + who.thanks + "»", lines = 4) {}
            }
        }
    }
}

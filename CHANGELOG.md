# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.5.1] - 2026-12-08

### Fixed
- **A resident's goods sold by mistake (#20):** a request counts the bales in the pack, so goods brought for a resident and sold at their market were lost to them. Now such a bale says who is waiting for it, comes first in the market, and in the resident's quarter has «Give» in place of the price (it can still be sold). The steward no longer sells on the way what a resident is waiting for.

<!-- tg
Товар, который ждёт житель, больше не уходит на рынок по ошибке: на нём написано, кто его ждёт
В квартале жителя вместо цены теперь кнопка «Отдать», а управляющий не продаёт такой товар по дороге
-->

## [1.5.0] - 2026-12-04

### Added
- **A pause on the way (#18):** at a long transfer the ride can be put on pause – on the gates screen or from the notification. Paused, it doesn't end by itself and the way isn't counted; going on, it picks up from where you are, without a jump. A pause forgotten for three hours ends the ride.
- **The pack from the map (#19):** the map has the pack's badge too, so what you carry and what it fetches can be seen without going round by the market.

<!-- tg
Поездку можно поставить на паузу на долгой пересадке – она не закончится сама, кнопка есть и в уведомлении
Вьюк теперь открывается прямо с карты – значок внизу слева
-->

## [1.4.0] - 2026-11-29

### Added
- **Ranks above the merchant prince.** Caravan master (7 000), Merchant vizier (12 000), Keeper of the Silk Road (20 000), Lord of the bazaars (32 000) and Legend of the caravans (50 000). Each comes with a gift of coins from the guild (600–3 500), once, and a lasting privilege: more places in the pack, dearer sales, one more rumour a day. The guild card shows what the next rank brings and the privileges already held.
- **Roads past the Silk road.** A route of 60 trips becomes a Royal road (+5 renown and +10 coins for every trip on it), of 100 a Legendary way (+15 and +25).
- **Four buildings for the great roads.** On a Royal road: a covered bazaar (+15% to sale prices at both ends, 5 000) and a moneychanger (+20 coins a trip, 6 000). On a Legendary way: a triumphal arch (+30 renown a trip, 9 000) and an observatory (+4 places in the pack, 12 000).
- **The merchants' second chapter.** A merchant who is already a friend has four harder trials: bigger deliveries, rides of 10–12 km, 600–800 coins of profit, five of their goods sold. The last makes them a sworn friend, and goods of their kind sell 10% dearer everywhere. The guild's merchants tile counts sworn friends.

<!-- tg
Звания выше торгового князя: караван-баши, купеческий визирь, хранитель Шёлкового пути, повелитель базаров и легенда караванов – с подарками от гильдии и привилегиями
Пути растут дальше Шёлкового: Царский тракт и Легендарный путь, на них – крытый базар, меняльная лавка, триумфальная арка и обсерватория
У купцов-друзей вторая глава: четыре испытания, а в конце – побратимство и товары их вида дороже везде
-->

## [1.3.1] - 2026-11-26

### Fixed
- A resident's next letter named the quarter of the previous one until it was taken, then went somewhere else.

<!-- tg skip -->

## [1.3.0] - 2026-11-26

### Added
- **Residents with long errands (#16).** Twelve townsfolk settle in the quarters you keep coming back to (three visits). Each has a little story in three requests with no deadline: carry a letter to a named quarter 2–8 km away (delivered by riding in, reported from anywhere), bring certain goods, bring a good bought at least 5 km away, find a rarity at the night market – the little scarlet flower among them. Up to three at once, 50/90/160 coins and renown each; finished stories go into the book of thanks. A «Residents» tile in the guild and a line on the quarter's page.
- **Gifts for full sets of curios (#17).** A full set of five gives 250 coins and 60 renown once and a lasting favour of the road: its quarter's goods sell 5% dearer, one more rarity at the night market, +5 renown per metro ride, two roadside finds on rides of 8 km and more, or fragile goods breaking half as often. All sixty make you the Keeper of curios (+1000 coins, +300 renown). The book shows each set's favour and a seal on the complete ones; sets already full are paid on the update.
- **Change a quarter's kind (#14).** «Change the quarter's kind» on its page: free the first time, 300 coins after that. A kind picked by hand is never overruled by the map.
- **Abandon a route (#15).** «Abandon the route» at the bottom of its page, with a warning when something is built on it. Riding there again starts a new track.

### Fixed
- **Not everything is «Gardens» any more (#14).** Every lawn between blocks and along roads counted towards gardens, so most of a city – even an airport – came out green. Only parks, gardens and woods count now, and airports make a gate quarter. Measured on 21 districts of four cities: gardens 6 of 21 instead of 11. Quarters already known keep their kind.

<!-- tg
В кварталах, где вы часто бываете, появились жители с долгими просьбами без срока: отвезти письмо, привезти товар, достать аленький цветочек
За полный набор диковин теперь дают монеты, славу и постоянный бонус, а за все 60 – звание «Хранитель диковин»
Вид квартала можно сменить: первый раз бесплатно. Ненужные пути можно забросить
Газоны больше не превращают полгорода в сады, а аэропорт теперь – Ворота
-->

## [1.2.1] - 2026-11-25

### Fixed
- **A ride no longer ends itself too early.** It ended after eight minutes without a good GPS position: a long jam, a train or a phone deep in a bag cut it short, and the rest of the way was lost. Now a ride standing still ends after 20 minutes, one with no positions at all after 45, and rough positions that show it moving keep it going. The end is still where it last moved.
- **The metro's stations load.** The picker hung on «Loading the stations…» and then said there was no network or no metro: the map's public servers are often slow, and the question was heavy. Stations now load with a light question first, ahead of the ride when home is set, also without a home, and the picker tells a busy server from no metro, with «Try again».
- **Questions to the map no longer hang for minutes.** A slow server trickling its answer kept the time limit from working; now every question gives up on time.

<!-- tg
Поездка больше не обрывается сама через 8 минут: пробка, электричка или пропавший GPS не съедают остаток пути
Станции метро снова загружаются, а если сервер карты занят – можно попробовать ещё раз
-->

## [1.2.0] - 2026-11-24

### Changed
- **The metro needs no GPS.** A ride through the dwarf tunnels takes one position at the entrance and one at «Arrived», and the GPS sleeps in between instead of hunting for satellites under the ground. When a position can't be found, the station is picked from a list of the city's stations (from OpenStreetMap, nearest first, with search).

### Fixed
- **Long metro rides are no longer lost.** With no fixes under the ground, a metro ride ended itself after eight minutes at the entrance and was thrown away as too short. It now waits for the exit.

<!-- tg
Метро без GPS: караван отмечает вход и выход, а между ними не тратит батарейку. Если сигнала нет – станцию можно выбрать из списка
Исправлено: поездки в метро дольше 8 минут больше не пропадают
-->

## [1.1.0] - 2026-11-22

### Added
- **Goods a contract asks for stand out at the market (#10):** a gold wash and «📜 contract: 3 → «Gardens»» when buying; when selling, «counts for a contract here» or where to take it.
- **Quarters left out of the rumours (#12):** «Leave out of rumours» on a quarter's page, and «bring back» to undo.

### Fixed
- **A quarter keeps the kind it was visited with (#13):** when the map servers didn't answer, a quarter got a stand-in kind, and the real answer later turned a morning's «waterfront» into evening «gardens». A kind already seen on a visit now stays.
- The contracts tile says «2 taken · 1 more possible» instead of «2/3», which read as «there should be three» (#11).

<!-- tg
Товары по взятым контрактам на рынке подсвечены – сразу видно, что и куда везти
Квартал можно убрать из слухов, если вы туда больше не ездите
Исправлено: квартал больше не меняет вид после того, как вы в нём побывали, а плитка контрактов пишет понятно – «взято 2 · можно ещё 1»
-->

## [1.0.5] - 2026-11-21

- Rides through woods, fields and the edges of town open quarters of their own (#9). Where the map's named places are kilometres apart, a ride more than 1.5 km from every quarter opens a new one on the spot. It is named after what is near – a hamlet, a station, a dacha settlement, a park, a wood or a lake, else the road – or, with nothing named around, gets a name of the wilds.

<!-- tg
Больше не придётся ездить внутри двух огромных кварталов: если поблизости нет ни одного квартала, новый появится прямо в пути
Такие кварталы называются по ближайшему посёлку, станции, лесу, озеру или дороге, а в глуши получают сказочные имена
-->

## [1.0.4] - 2026-11-21

- Quarters of the same kind are no longer copies of each other. Each one has a speciality (one of its own goods, sold cheaper), a daily import from another kind of quarter, and one good it wants above all and pays extra for (#6). A bale sold back where it was bought fetches little.
- Contracts wrap instead of being cut off; tap one to see what to do: where to buy the good, which quarter to carry it to, by when, and what comes back (#5).
- Jams are counted properly: a stop becomes a jam only if the ride moves on within 20 minutes. GPS drift of a phone lying indoors no longer adds jam time or kilometres, and a forgotten ride ends by itself again (#7).
- Dwarf tunnel curios can be found without an underground: on a ride through a forge quarter after dark (#1).

<!-- tg
Кварталы одного вида больше не одинаковые: у каждого свой фирменный товар, привоз дня и товар, за который там платят больше
Контракты видны целиком, а по тапу объясняется, где купить товар и куда его отвезти
Пробки считаются честно: стоянка дома и дрожание GPS больше не идут в зачёт
Диковины «Гномьих ходов» теперь можно найти и в городе без метро – в квартале кузниц после заката
-->

## [1.0.3] - 2026-11-21

- Fixed: when the map server was overloaded, it could answer with an empty list, and the app took that for a city with no quarters. You stayed «Beyond the city gates» for good. Such answers are now retried, and if no quarters were found, the search starts over by itself after the update.
- Towns, villages and hamlets count as quarters too, so the land between city districts and around small towns is no longer empty. Places without a Russian name show their English one instead of the local script (#3).
- Daily orders and rumours show in full instead of being cut off after one line; an unfinished order says «not yet» (#2).

<!-- tg
Исправили ошибку, из-за которой кварталы не загружались и вы всё время оказывались «за городскими воротами». После обновления они загрузятся сами
Посёлки и деревни вокруг города тоже стали кварталами, так что за городом теперь можно торговать
Поручения дня и слухи теперь видны целиком, без обрезанных строк
-->

## [1.0.2] - 2026-11-21

- Quarters load ring by ring: the nearest ones (3 km) first, then 6 and 9 km in the background. The start waits 15 seconds at most; when the map server is busy you get in at once and the quarters come later by themselves, instead of «Couldn't load the quarters».

<!-- tg
Больше не застрянете на «Не удалось загрузить кварталы»: игра начнётся, даже если сервер карт занят
Сначала подгружаются ближайшие кварталы, остальные появятся сами через минуту-другую
-->

## [1.0.1] - 2026-11-21

- Fixed: a quarter's kind was never read from OpenStreetMap – the count query always came back empty, so every quarter got a made-up kind. Kinds are now real, and quarters already met are checked again the next time you are in them.

<!-- tg
Исправили ошибку: вид квартала раньше не определялся по карте и выбирался наугад
Теперь сады, набережные и кузни настоящие, а уже знакомые кварталы перепроверятся, когда вы снова туда приедете
-->

## [1.0.0] - 2026-11-21

First release.

- Your city's real districts (OpenStreetMap) become market quarters of eight kinds, each with its own goods; buy in one, sell in another.
- Rides by car, bus, tram, underground or as a passenger; nothing to tap while driving, a steward sells marked goods on the way.
- Eight merchants with four-request stories, a trading house of ten buildings, guild orders, rumours, weekly city events, weekend fairs and a night market.
- Perishable and fragile goods, guild contracts with a deposit, stalls in other quarters, trade routes with buildings.
- A book of sixty curios found on rides, road meetings with a choice, real weather at the end of a ride.
- First steps that lead a new merchant through the game; a notification when the phone connects to your car; a quick-settings tile.
- Russian and English, light and dark themes.

<!-- tg
Новое приложение: торгуйте между кварталами своего города во время обычных поездок
Восемь купцов со своими историями, торговый дом из десяти построек и книга из шестидесяти диковин
За рулём ничего нажимать не нужно – рынок открывается на стоянке
-->

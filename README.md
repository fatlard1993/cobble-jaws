# Cobble Jaws

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/cobble-jaws"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Sharks in the warm seas. Leave one alone and it leaves you alone. Hit it, or swim too close to its pup, and it comes for you.

![A shark and its pup swimming over a sunken shipwreck, seen from under the water](screenshots/shark.jpg)

The ocean has dolphins, squid, fish and a turtle on the beach, and nothing in it that is a reason to look down when you are swimming. This puts a shark in the water: something that minds its own business, eats the fish, and is very much worth not annoying.

## The shark

| | Shark | Dolphin, for comparison |
|---|---|---|
| Where | warm, lukewarm and deep lukewarm ocean, ocean, deep ocean | the same |
| Size | grown, from a little bigger than a dolphin to half again that; most are near the small end | |
| Health | 23 to 34, with its size | 10 |
| Bite | 4.6 to 6.8, with its size | 3 |
| Temper | ignores you unless hit, or unless you come near its pup | ignores you unless hit |
| Eats | fish, squid, small animals in the water | nothing |
| Breathes | water | air |

**Passive unless provoked.** A shark will swim right past you. Hit one and it turns on you, and so does the rest of its pod.

**Near a pup, it is provoked already.** Sharks come in pods of one or two, and now and then one is a pup. Come within eight blocks of a pup and any adult shark near it comes for you, the way a polar bear does over its cub.

**It hunts.** Every so often a shark looks around for something to eat: cod, salmon, tropical fish, squid, glow squid, or any small animal in the water with it, such as a chicken, a rabbit, a frog or a calf that has wandered in. It eats what it kills, so nothing is left floating, and a meal heals it. It leaves pufferfish alone, and it leaves pets alone.

**It is not a dolphin.** It swims as fast as one, but it breathes water, so it never breaks off a chase to surface. It doesn't swim alongside you handing out Dolphin's Grace, won't take a fish from your hand or lead you to treasure, and doesn't push items around. It does like to circle a boat.

**Killing one** drops two or three whitefish (raw cod), cooked if it was on fire. A pup drops nothing.

**There is a Shark Spawn Egg**, with the other spawn eggs in creative.

## Its own animal

A shark is an animal of its own, with its own spawns, loot and behaviour, and its own body: a tall raked dorsal fin, an upright tail with the long lobe on top, a blunt snout over a row of teeth, gill slits, and a dark back over a white belly. It swims by sweeping its tail side to side, the tail fin a beat behind, harder the faster it goes; hanging still it barely moves; and it throws its head back to bite.

## Spawning

Sharks are added on top of the dolphins, not in place of them: half as common as dolphins in the warm seas and as common as them in the open ocean, in pods of one or two.

## Fishing for them

With [Minedew Fishing](https://github.com/fatlard1993/minedew-fishing) 1.1.0 or later installed, a shark can take your bait wherever sharks live: about one bite in thirty, and one in sixteen in deep water. It fights its own way on the bar, with hard lunges and every so often a frenzy, and its size is rolled like any fish's, with rain, night and deep water all pushing it bigger.

- **Small or medium:** landed like a fish and cut into **whitefish fillets**, two for a small one and three for a medium one.
- **Large or trophy:** not landed. It comes up out of the water **alive, angry and coming at you**, bigger than most wild sharks (a trophy as big as the biggest) and set on you. The fillets are whatever you can take off it. The first one earns **We're Gonna Need a Bigger Boat**.

Without Minedew Fishing there is no shark fishing; the sharks are simply in the sea.

## For server owners

Server-side, with [Fabric API](https://modrinth.com/mod/fabric-api) beside it; [Pandorical](https://github.com/fatlard1993/pandorical) carries the client's half.

### Pandorical

Pandorical is required on the server, and on a player's client to see sharks as sharks; the mod will not load without it on the server, and `fabric.mod.json` names the oldest it accepts.

**Without Pandorical client-side**, a Java game cannot join: the shark and its egg are new to the game, and the server's registry check turns away a game that lacks them. A player who gets in without it, such as a Bedrock player through [Pandorical Geyser](https://github.com/fatlard1993/pandorical-geyser), or one whose Pandorical is too old to draw a creature from its model alone, sees each shark as a dolphin, and it still bites like a shark. A dolphin that comes for you is a better warning than a shark you can't see.

A shark's thrash, hurt, death, bite and feeding are a voice of its own, made from wet slaps and thuds, never a salmon's or a dolphin's that would say one of those was there. A player without Pandorical client-side hears the water it moves through but not its voice.

### Commands

A shark is `cobble-jaws-justfatlard:shark`, so `/summon cobble-jaws-justfatlard:shark` makes one.

### Development

Installing and the art pipeline are in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).

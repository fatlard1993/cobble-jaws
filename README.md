# Cobble Jaws

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/cobble-jaws"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Sharks in the warm seas. Leave one alone and it leaves you alone. Hit it, or swim too close to its pup, and it comes for you.

![A shark and its pup swimming over a sunken shipwreck, seen from under the water](screenshots/shark.jpg)

The ocean has dolphins, squid, fish and a turtle on the beach, and nothing in it that is a reason to look down when you are swimming. This puts a shark in the water: something that minds its own business, eats the fish, and is very much worth not annoying.

## Good to know

- **Passive unless provoked.** A shark will swim right past you. Hit one and it turns on you, and so does the rest of its pod.
- **Near a pup, it is provoked already.** Come within eight blocks of a pup and any adult shark near it comes for you.
- **It breathes water**, so it never breaks off a chase to surface.
- **Killing one** drops two or three whitefish (raw cod).
- **With [Minedew Fishing](https://github.com/fatlard1993/minedew-fishing)**, a shark can take your bait, and a large one comes up out of the water alive, angry and coming at you.

## Learn more

- [The shark](docs/shark.md): where it lives, its health and bite beside a dolphin's, what it hunts and eats, how it differs from a dolphin, its body, and how common it is.
- [Fishing for them](docs/fishing.md): how often one bites, how it fights on the bar, and what each size gives you.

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

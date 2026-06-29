# Beacon Blocker

A small Fabric mod that makes tinted glass interact meaningfully with beacon beams.

In vanilla Minecraft, tinted glass blocks both the beacon beam and its effects entirely. This mod changes that: placing tinted glass above a beacon lets effects continue through it as normal, but visually caps the beam at the glass — the beam does not render above it.

Optionally, you can also cap the effect range at the tinted glass height, so players above the glass do not receive effects even though the beacon itself remains active.

## Requirements

- Minecraft 26.2
- Fabric Loader 0.19.3+
- Fabric API 0.153.0+26.2

## Installation

Drop the `.jar` file into your `mods/` folder.

## Configuration

A config file is created at `config/beacon-blocker.json` on first launch.

```json
{
  "capBeamHeight": true,
  "capEffectHeight": false
}
```

| Option           | Default | Description                                                                                                                          |
|------------------|---------|--------------------------------------------------------------------------------------------------------------------------------------|
| `capBeamHeight`  | `true`  | The beacon beam stops rendering at the tinted glass block. This option only works client-side due to where beacon-rendering happens. |
| `capEffectHeight` | `false` | Players above the tinted glass do not receive beacon effects. This option only works server-side.                                    |

## Multiplayer

`capBeamHeight` is read from the client config and only affects what they see.

`capEffectHeight` is read from the server config and affects all players on that server. Individual client values for this option are ignored in multiplayer.

## Single Player

Both config option are read from the config file for that world.

## License

CC0-1.0
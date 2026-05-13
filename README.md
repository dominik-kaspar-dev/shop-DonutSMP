# ShopDonutSMP

Brings DonutSMP's shop to your own server with a fast, buy-only GUI.

## Build

- Java 17+
- Maven: `mvn -q -DskipTests package`
- Output: `target/shop-donutsmp-1.0.0.jar`

## Install

1. Drop the jar into your server's `plugins` folder.
2. Install Vault and PlayerPoints if you want VAULT and PLAYERPOINTS currencies.
3. Start the server once to generate configs, then customize them.

## Configuration

This plugin uses a categories file plus per-shop files:

- `config.yml` controls the quantity selector GUI and messages.
- `categories.yml` defines the main menu (categories + layout).
- `shops/<slug>.yml` defines each shop menu.

### categories.yml

Each category key is a slug that maps to `shops/<slug>.yml`.

```
gui:
	title: "&8Categories"
	size: 27
	border:
		material: GRAY_STAINED_GLASS_PANE
		name: " "
		slots: [0,1,2,3,4,5,6,7,8,9,17,18,19,20,21,22,23,24,25,26]
		fill-empty: true

categories:
	end:
		material: END_STONE
		name: "&eEnd"
		lore:
			- "&7Blocks and items from the End."
		slot: 11
```

### shops/<slug>.yml

Each item defines material, name, price, currency type, and slot.

```
gui:
	title: "&8End Shop"
	size: 54
	border:
		material: GRAY_STAINED_GLASS_PANE
		name: " "
		slots: []
		fill-empty: true

items:
	end_stone:
		material: END_STONE
		name: "&eEnd Stone"
		price: 5
		currency: VAULT
		slot: 10
```

### Currency types

Supported values for `currency` are:

- `VAULT`
- `PLAYERPOINTS`

If a dependency is missing, the currency is disabled and items show as unavailable.

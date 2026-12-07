# Renegade Immortal (仙逆) - Minecraft Mod

A high-quality Minecraft Forge 1.20.1 mod based on the cultivation novel **"Renegade Immortal" (仙逆 / Xian Ni)** by **Er Gen** (耳根).

## Features

### 🏮 Cultivation System
- **6 Realms** (境界): Qi Condensation (炼气) → Foundation Establishment (筑基) → Core Formation (结丹) → Nascent Soul (元婴) → Spirit Severing (化神) → Ascension (飞升)
- **13 Stages per Realm** (层次): Initial → Early → Middle → Late → Peak → Pseudo → Half-Step → Quasi → True → Grand Completion → Perfection → Transcendent → Breakthrough Ready
- **Breakthrough Mechanics**: Comprehension (悟道), Heart Demons (心魔), Heavenly Tribulation (天劫)
- **Qi System**: Meditation (冥想), Spirit Stones (灵石), Spirit Gathering Arrays (聚灵阵)
- **Karma & Fate** (因果命运): Cause/Effect tracking, Fate Threads, Heaven's Will

### ⚡ Spell System (神通术法)
Wang Lin's signature spells implemented with custom animations:
- **Restriction (禁制)** - Space sealing, enemy binding, restriction fields
- **Call the Wind (唤风)** - Wind vortex, entity pushing, battlefield control
- **Summon the Rain (唤雨)** - Weather manipulation, ally healing, enemy damage
- **Finger of Death (指死)** - % max health true damage, soul absorption
- **Karma (因果)** - Cause/Effect manipulation, karma threads between entities
- **Time Stop (时间静止)** - Area time freeze, channeled, Qi consumption
- Plus: Sword Qi, Formations, Soul techniques, Body Refinement, Divination

### 🗡️ Artifact & Equipment
- **Flying Swords** (御剑) - Controllable projectile entities with tiers
- **Formation Flags** (阵旗) - Linkable flags creating large-scale arrays
- **Cultivation Chambers** (洞府) - Personal dimension with meditation boosts
- **Soul Weapons** - Weapons that level up, gain artifact spirits

### 🐉 Spirit Beasts (灵兽)
- Tameable beasts with cultivation realms
- Evolution system: Normal → Spirit → Ancient
- Beast cores for crafting and upgrades

### ✨ High-Quality Animations (GeckoLib 4.x)
- Custom Blockbench models with 10+ animations per entity
- Particle effects synced with animations
- Spell casting animations with visual feedback
- Cultivation aura particles based on realm/stage

## Development Setup

### Prerequisites
- Java 21
- IntelliJ IDEA or VS Code
- Blockbench (for model/animation editing)

### Building
```bash
# Clone and build
git clone <repo>
cd renegade-immortal
./gradlew build

# Run client
./gradlew runClient

# Run server
./gradlew runServer
```

### Asset Pipeline (Blockbench → GeckoLib)

1. **Create Model in Blockbench**
   - File → New → Java Entity (GeckoLib)
   - Set texture size (128x128 recommended)
   - Create bones matching the geo.json structure

2. **Create Animations**
   - Animate tab → New Animation
   - Use keyframe or procedural animation
   - Export as `animation.json`

3. **Export Files**
   - File → Export → GeoJSON (.geo.json) → `src/main/resources/assets/renegadeimmortal/geo/`
   - File → Export → Animation (.animation.json) → `src/main/resources/assets/renegadeimmortal/animations/`
   - Texture → `src/main/resources/assets/renegadeimmortal/textures/entity/`

4. **Register in Code**
   ```java
   // Model
   public class MyEntityModel extends GeoModel<MyEntity> {
       @Override
       public ResourceLocation getModelResource(MyEntity animatable) {
           return ResourceLocation.fromNamespaceAndPath(MODID, "geo/my_entity.geo.json");
       }
   }

   // Renderer
   public class MyEntityRenderer extends GeoEntityRenderer<MyEntity> {
       public MyEntityRenderer(EntityRendererProvider.Context context) {
           super(context, new MyEntityModel());
       }
   }

   // Register in ClientModSetup
   event.registerEntityRenderer(ModEntities.MY_ENTITY.get(), MyEntityRenderer::new);
   ```

## Project Structure

```
src/main/java/com/renegadeimmortal/
├── RenegadeImmortal.java          # Main mod class
├── Config.java                    # Configuration
├── cultivation/                   # Cultivation system
│   ├── Realm.java                 # 6 Realms enum
│   ├── Stage.java                 # 13 Stages enum
│   ├── CultivationData.java       # Player cultivation data
│   └── CultivationSystem.java     # System manager
├── spell/                         # Spell system
│   ├── Spell.java                 # Base spell class
│   ├── SpellCategory.java         # Spell categories
│   ├── SpellRegistry.java         # Spell registration
│   └── spells/                    # Individual spell implementations
├── entity/                        # Custom entities
│   ├── SpiritBeastEntity.java     # Tameable spirit beasts
│   ├── FlyingSwordEntity.java     # Controllable swords
│   ├── TribulationLightningEntity.java
│   └── HeartDemonEntity.java
├── init/                          # Registry initialization
│   ├── ModItems.java
│   ├── ModBlocks.java
│   ├── ModEntities.java
│   ├── ModParticles.java
│   ├── ModSoundEvents.java
│   ├── ModAttributes.java
│   ├── ModMenus.java
│   └── ModBlockEntities.java
├── network/                       # Networking
│   ├── PacketHandler.java
│   └── packets/                   # Packet implementations
├── client/                        # Client-side code
│   ├── ClientCultivationData.java
│   ├── ClientEventHandler.java    # HUD, keybinds
│   ├── CultivationScreen.java     # Cultivation GUI
│   ├── model/                     # GeckoLib models
│   └── renderer/                  # GeckoLib renderers
├── item/                          # Custom items
│   ├── SpiritStoneItem.java
│   ├── SpellScrollItem.java
│   └── CultivationScrollItem.java
├── block/                         # Custom blocks
│   ├── MeditationMatBlock.java
│   ├── SpiritGatheringArrayBlock.java
│   ├── FormationFlagBlock.java
│   └── CultivationChamberBlock.java
├── menu/                          # Container menus
│   └── CultivationChamberMenu.java
└── util/                          # Utilities
    └── CultivationUtil.java       # Capability helpers
```

## Adding New Spells

1. Create spell class in `spell/spells/`:
```java
public class MySpell extends Spell {
    public MySpell() {
        super(new Builder("my_spell", "My Spell", "我的术法", SpellCategory.WIND)
                .minRealmTier(2)
                .baseQiCost(200)
                .baseCooldownTicks(200)
                .maxLevel(10)
                .animationName("wind_cast"));
    }

    @Override
    protected void onCast(Player player, int level) { /* implementation */ }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) { /* implementation */ }
}
```

2. Register in `SpellRegistry.init()`
3. Add scroll item in `ModItems`
4. Create Blockbench animation named `wind_cast`
5. Add translations to lang files

## Adding New Realms/Stages

1. Add to `Realm` and `Stage` enums
2. Update `CultivationData.recalculateMaxQi()` for Qi scaling
3. Add breakthrough logic in `attemptBreakthrough()`
4. Create realm-specific particles/effects
5. Add translations

## Configuration

Edit `config/renegadeimmortal-common.toml`:
```toml
[cultivation]
baseQiGainRate = 0.5           # Qi per tick from meditation
breakthroughBaseChance = 30    # Base breakthrough % (1-100)
enableTribulationDamage = true
tribulationCooldownTicks = 24000
karmaGainMultiplier = 1.0
enablePermadeathOnFailedAscension = false
maxQiStorageBase = 1000
qiRegenRatePerTick = 0.1

[client]
showQiHud = true
showCultivationParticles = true
showSpellTrajectories = true
particleQuality = 2
```

## Key Bindings (Default)
- **M** - Toggle Meditation
- **B** - Attempt Breakthrough
- **K** - Open Cultivation Menu

## Credits

- **Original Novel**: "Renegade Immortal" (仙逆) by Er Gen (耳根)
- **Mod Loader**: NeoForge/Forge 1.20.1
- **Animation Library**: GeckoLib 4.x by Bernie
- **Modeling Tool**: Blockbench
- **Development Team**: Renegade Immortal Mod Team

## License

MIT License - See LICENSE file for details.

---

*"I, Wang Lin, will defy the heavens!"* — 王林："我命由我不由天！"
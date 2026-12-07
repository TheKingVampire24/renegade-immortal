# 仙逆 - Minecraft 模组

基于耳根大神的经典修仙小说 **《仙逆》** 开发的高质量 Minecraft Forge 1.20.1 模组。

## 核心特色

### 🏮 修仙体系
- **六大境界**：炼气期 → 筑基期 → 结丹期 → 元婴期 → 化神期 → 飞升
- **每境十三层**：初期 → 前期 → 中期 → 后期 → 巅峰 → 假丹/假婴 → 半步 → 准 → 真 → 大成 → 圆满 → 超脱 → 破境
- **破境机制**：悟道值、心魔、天劫三重考验
- **灵气系统**：打坐冥想、灵石吸收、聚灵阵法
- **因果命运**：因果线追踪、命运丝、天道意志

### ⚡ 神通术法
完美还原王林招牌神通，带有专属动画特效：
- **禁制** - 封锁空间，禁锢敌人，布下禁制阵法
- **唤风** - 呼风唤雨，狂风扫荡战场
- **唤雨** - 操控天象，治愈友军雷霆重创敌军
- **指死** - 一指点出，死气缠绕，按最大生命值百分比造成真实伤害
- **因果** - 操控因果律，惩恶扬善
- **时间静止** - 定住区域时间，需引导维持
- 另有：剑气、阵法、神魂、炼体、占卜等六大流派

### 🗡️ 法宝装备
- **御剑飞行** - 可控投射物实体，多阶品质
- **阵旗连接** - 可连接的阵旗形成大型阵法
- **洞府系统** - 个人专属空间，冥想加成
- **器灵系统** - 随等级成长、诞生器灵的本命法宝

### 🐉 灵兽系统
- 可驯服的多阶灵兽：普通 → 灵兽 → 远古凶兽
- 进化系统，兽核提炼与强化

### ✨ 影视级动画 (GeckoLib 4.x)
- Blockbench 制作的精细模型，每实体 10+ 套动画
- 粒子特效与动画完美同步
- 施法动画带视觉反馈
- 根据境界阶数变化的修仙气息粒子

## 开发环境搭建

### 前置需求
- Java 21
- IntelliJ IDEA 或 VS Code
- Blockbench (模型/动画制作)

### 构建运行
```bash
# 克隆构建
git clone <repo>
cd renegade-immortal
./gradlew build

# 运行客户端
./gradlew runClient

# 运行服务端
./gradlew runServer
```

### 资源管线 (Blockbench → GeckoLib)

1. **Blockbench 建模**
   - 文件 → 新建 → Java Entity (GeckoLib)
   - 设置贴图尺寸 (推荐 128x128)
   - 按 geo.json 结构创建骨骼

2. **制作动画**
   - 动画标签 → 新建动画
   - 关键帧或程序化动画
   - 导出为 `animation.json`

3. **导出文件**
   - 文件 → 导出 → GeoJSON (.geo.json) → `src/main/resources/assets/renegadeimmortal/geo/`
   - 文件 → 导出 → Animation (.animation.json) → `src/main/resources/assets/renegadeimmortal/animations/`
   - 贴图 → `src/main/resources/assets/renegadeimmortal/textures/entity/`

4. **代码注册**
   ```java
   // 模型类
   public class MyEntityModel extends GeoModel<MyEntity> {
       @Override
       public ResourceLocation getModelResource(MyEntity animatable) {
           return ResourceLocation.fromNamespaceAndPath(MODID, "geo/my_entity.geo.json");
       }
   }

   // 渲染器
   public class MyEntityRenderer extends GeoEntityRenderer<MyEntity> {
       public MyEntityRenderer(EntityRendererProvider.Context context) {
           super(context, new MyEntityModel());
       }
   }

   // ClientModSetup 注册
   event.registerEntityRenderer(ModEntities.MY_ENTITY.get(), MyEntityRenderer::new);
   ```

## 项目结构

```
src/main/java/com/renegadeimmortal/
├── RenegadeImmortal.java          # 主模组类
├── Config.java                    # 配置类
├── cultivation/                   # 修仙系统
│   ├── Realm.java                 # 六大境界枚举
│   ├── Stage.java                 # 十三层次枚举
│   ├── CultivationData.java       # 玩家修仙数据
│   └── CultivationSystem.java     # 系统管理器
├── spell/                         # 神通系统
│   ├── Spell.java                 # 神通基类
│   ├── SpellCategory.java         # 神通流派
│   ├── SpellRegistry.java         # 神通注册
│   └── spells/                    # 具体神通实现
├── entity/                        # 自定义实体
│   ├── SpiritBeastEntity.java     # 灵兽
│   ├── FlyingSwordEntity.java     # 御剑
│   ├── TribulationLightningEntity.java
│   └── HeartDemonEntity.java
├── init/                          # 注册初始化
│   ├── ModItems.java
│   ├── ModBlocks.java
│   ├── ModEntities.java
│   ├── ModParticles.java
│   ├── ModSoundEvents.java
│   ├── ModAttributes.java
│   ├── ModMenus.java
│   └── ModBlockEntities.java
├── network/                       # 网络包
│   ├── PacketHandler.java
│   └── packets/                   # 具体包实现
├── client/                        # 客户端代码
│   ├── ClientCultivationData.java
│   ├── ClientEventHandler.java    # HUD、按键绑定
│   ├── CultivationScreen.java     # 修仙面板 GUI
│   ├── model/                     # GeckoLib 模型
│   └── renderer/                  # GeckoLib 渲染器
├── item/                          # 自定义物品
│   ├── SpiritStoneItem.java
│   ├── SpellScrollItem.java
│   └── CultivationScrollItem.java
├── block/                         # 自定义方块
│   ├── MeditationMatBlock.java
│   ├── SpiritGatheringArrayBlock.java
│   ├── FormationFlagBlock.java
│   └── CultivationChamberBlock.java
├── menu/                          # 容器菜单
│   └── CultivationChamberMenu.java
└── util/                          # 工具类
    └── CultivationUtil.java       # Capability 辅助
```

## 新增神通开发流程

1. 在 `spell/spells/` 创建神通类
2. 在 `SpellRegistry.init()` 注册
3. 在 `ModItems` 添加卷轴物品
4. Blockbench 制作对应动画 (如 `wind_cast`)
5. 语言文件添加翻译

## 新增境界/层次

1. 在 `Realm` 和 `Stage` 枚举添加
2. 更新 `CultivationData.recalculateMaxQi()` 灵气公式
3. 在 `attemptBreakthrough()` 添加破境逻辑
4. 制作境界专属粒子/特效
5. 添加翻译

## 配置文件

编辑 `config/renegadeimmortal-common.toml`：
```toml
[cultivation]
baseQiGainRate = 0.5           # 冥想每tick获得灵气
breakthroughBaseChance = 30    # 基础破境成功率 (1-100)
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

## 默认按键
- **M** - 切换冥想
- **B** - 尝试破境
- **K** - 打开修仙面板

## 致谢

- **原著小说**：《仙逆》- 耳根
- **模组加载器**：NeoForge/Forge 1.20.1
- **动画库**：GeckoLib 4.x by Bernie
- **建模工具**：Blockbench
- **开发团队**：Renegade Immortal Mod Team

## 许可证

MIT License - 详见 LICENSE 文件。

---

**"我命由我不由天！"** — 王林
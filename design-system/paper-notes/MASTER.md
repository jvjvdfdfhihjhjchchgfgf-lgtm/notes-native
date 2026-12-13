# 纸上笔记 · 设计系统（MASTER）

> 纸墨编辑风：暖纸、墨黑、朱砂。动效如纸与墨——错峰、弹簧、印章。
> 依据 ui-ux-pro-max：Productivity Tool → Flat + Micro-interactions；Notes & Writing 暖纸配色；Swiss 极简排版；reduced-motion 强制支持。

## 色彩

| Token | 浅色 | 深色 | 用途 |
|---|---|---|---|
| paper | `#F6F1E7` | `#131210` | 页面底色 |
| surface | `#FFFDF7` | `#1D1A15` | 卡片/纸面 |
| ink | `#1E1A15` | `#EDE5D7` | 主文字 |
| muted | `#6F6558` | `#A79D8D` | 次要文字 |
| line | `#E3DACA` | `#353027` | 分隔/描边 |
| accent（朱砂） | `#B0432B` | `#E2876B` | 印章/主按钮 |
| accentSoft | `#F4DED5` | `#3B241C` | 选中/标签底 |
| success | `#2E6B4F` | `#7FC39D` | 已保存/置顶 |
| danger | `#A12B2B` | `#E08A8A` | 删除 |

分层靠边框与色调，不堆重阴影。

## 字体

- 标题：系统 serif（Noto Serif CJK），display 34 / headline 28 / cardTitle 20
- 正文：系统 sans-serif，16sp，行高 27sp（≈1.7）
- 标签/日期：系统 monospace，11sp，字距 1.6sp
- 不打包中文字体（避免 APK +10MB）

## 形状与间距

- 卡片 20dp / 置顶封面 28dp / 按钮 14dp / 药丸 999dp
- 4/8dp 节奏；屏幕边距 20dp；区块间距 28dp；卡片间距 14dp
- 触控目标 ≥48dp

## 动效 Token

| Token | 值 |
|---|---|
| instant / fast / base / slow / hero | 90 / 160 / 240 / 360 / 520 ms |
| emphasized | `CubicBezier(0.2, 0, 0, 1)` |
| spring | damping 0.72，stiffness medium-low |
| stagger | 35ms/项，最多 8 项 |

## 多点动效编排

| 场景 | 编排 |
|---|---|
| 首页进入 | 日期滑入 → 标题揭示 → 搜索药丸弹入 → 置顶卡上浮 → 卡片 35ms 错峰、旋转归零 |
| 卡片→详情 | sharedBounds 纸张变形，段落 70ms 错峰浮现 |
| 朱砂 FAB | 按下旋转 45°，三枚纸片弹簧错峰展开 |
| 滑动卡片 | 阻尼横移露出 置顶/归档/删除，过 40% 吸附 |
| 长按多选 | 卡片微缩，复选框弹簧弹出，顶栏变形 |
| 保存 | 对勾路径绘制 + 印章 1.35 弹跳 + 触感 + 「已盖印」 |
| 删除撤销 | 底部升起 + 5s 倒计时环收缩 |
| 归档入口 | 计数变化时脉冲 1.06 |

## 无障碍

- 读系统 ANIMATOR_DURATION_SCALE；≤0 视为减少动效
- 设置内提供「减少动效」开关
- 减少动效：全部瞬时切换，仅保留 120ms 交叉淡入
- 每屏主视觉动画 ≤2 个；列表只动 transform/alpha

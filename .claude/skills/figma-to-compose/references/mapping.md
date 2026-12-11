# Figma → Compose 변환 표

| Figma | Compose | Glance |
| --- | --- | --- |
| Auto Layout vertical | `Column` | `Column` |
| Auto Layout horizontal | `Row` | `Row` |
| itemSpacing | `Arrangement.spacedBy(토큰)` | `Spacer(GlanceModifier.height(...))` |
| padding | `Modifier.padding(토큰)` | `GlanceModifier.padding(...)` |
| width FILL | `Modifier.fillMaxWidth()` | `GlanceModifier.fillMaxWidth()` |
| width FIXED | `Modifier.width(X.dp)` | `GlanceModifier.width(X.dp)` |
| height HUG | (생략) | (생략) |
| cornerRadius | `Modifier.clip(RoundedCornerShape(토큰))` | `GlanceModifier.cornerRadius(X.dp)` (API 31+) |
| TEXT | `Text(stringResource(...), style = 토큰)` | `Text(context.getString(...), style = TextStyle(...))` |
| IMAGE fill | `AsyncImage`(Coil) | `Image(ImageProvider(bitmap))` |
| 스크롤 영역 | `LazyColumn` / `verticalScroll` | `LazyColumn` (Glance) |

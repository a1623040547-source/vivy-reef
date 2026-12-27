# 深海泡泡工厂 · Reef 1.1.1

需要支持 composition 1、SkillUserSpace 和 SkillPages.launchActivity 的 Vivy。通过技能开发从固定提交导入，审核后编译更新。打开技能直接横屏游玩，向后拖动泡泡发射；飞行时点按可触发分裂或脉冲。聊天中用 status 查询进度，play 申请打开游戏。

在包内用 ui_preview 检查 app.vivy.android.reef.reefCheck，渲染 ReefFrame，包含游戏源码与宿主 SkillUserSpace.kt，排除 ReefModule 和 ReefActivity。实机核对暂停、恢复、缩放、音频和存档。首次读取把旧 skill.reef 中的开关和成绩分开复制，不删除原记录。不得提交存档或偏好。

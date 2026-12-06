# 把项目上传到 GitHub：从零开始

> 适合第一次用 Git 的同学。全程只需要：在网页建一个空仓库 → 双击/运行一次上传脚本。
>
> **本机当前进度（2026-12-06）**：Git 2.56.1 已安装；本地仓库已按阶段提交并同步到 GitHub，
> 目前共 **10 条提交**：① 骨架与构建脚本 → ② core 公共层 → ③ 推箱子 → ④ 五子棋 AI →
> ⑤ 主菜单/入口 → ⑥ 测试 → ⑦ 文档与截图 → ⑧ ProjectInfo/分工文档 → ⑨ 截图与索引更新。
> 远程地址：`https://github.com/Sunyx-cmd/java-game-collection.git`。
> 后续修改代码时，按"改完 → `git add` → `git commit` → `git push`"继续迭代即可。
> 一次 `push` 会把 7 条提交记录一起上传，GitHub 上会按顺序显示，效果就是"分着上传"。
> 项目位置：`D:\deepseek\java-game-collection`

## 0. 先准备两样东西

1. **GitHub 账号**：浏览器打开 <https://github.com> → `Sign up` 注册（需要邮箱验证）。
2. **Git 工具**（二选一，推荐方案 A）：
   - 方案 A：**GitHub Desktop**（图形界面，最省心，自带 Git）
   - 方案 B：**Git for Windows**（命令行，需要记命令，但更"像课程作业"）

> 本机已通过 winget 安装 **Git 2.56.1**（路径 `C:\Program Files\Git\cmd\git.exe`）。
> 安装后**必须新开一个 PowerShell/终端窗口**才能直接使用 `git` 命令；旧窗口不会自动更新 PATH。
> 验证：新窗口执行 `git --version`，看到 `git version 2.56.1` 即成功。

## 1. 方案 A：GitHub Desktop（新手推荐）

1. 打开 <https://desktop.github.com>，下载 Windows 版并安装（一直点下一步即可）。
2. 启动后点 `Sign in to GitHub.com`，用浏览器登录你的账号。
3. 菜单 `File → Add local repository...`，选择文件夹：
   `D:\deepseek\java-game-collection`
   - 如果提示 "This directory does not appear to be a Git repository"，点 `create a repository` 即可（它会自动初始化）。
4. 左下角填写提交信息（Summary）：
   `feat: Java 期末项目 推箱子与五子棋（推箱子 + 五子棋 AI）`
   点 `Commit to main`。
5. 点右上角 `Publish repository`：
   - Name 填 `java-game-collection`
   - 不要勾选 `Keep this code private`（除非老师要求私有）
   - 点 `Publish repository`。
6. 完成！浏览器打开 `https://github.com/<你的用户名>/java-game-collection` 检查。

**优点**：不用敲命令，自动处理登录、分支、推送；以后改完代码点几下就能提交。

## 2. 方案 B：Git for Windows（命令行）

### 2.1 安装

1. 打开 <https://git-scm.com/download/win>，下载 `Git-2.xx.x-64-bit.exe`。
2. 双击安装，**一路点 Next 用默认选项**即可（关键默认项：`Git from the command line and also from 3rd-party software`、`Use Git from Windows Command Prompt`、`Checkout Windows-style, commit Unix-style`）。
3. 安装完成后**新开一个 PowerShell 窗口**（重要：旧窗口读不到新 PATH），执行：

```powershell
git --version
```

看到 `git version 2.x.x` 就说明装好了。

### 2.2 第一次使用先配置身份

```powershell
git config --global user.name "你的名字"
git config --global user.email "你的GitHub注册邮箱"
```

> 这里的邮箱最好和 GitHub 账号一致，提交记录才会显示你的头像和名字。

### 2.3 在网页上创建空仓库

1. 登录 GitHub → 右上角 `+` → `New repository`。
2. Repository name：`java-game-collection`。
3. 选择 `Public`（或按老师要求选 Private）。
4. **不要**勾选 `Add a README file`、`.gitignore`、`license`（我们本地已经有了）。
5. 点 `Create repository`，先不要关页面，等会儿要用到仓库地址。

### 2.4 本地初始化并上传

在 PowerShell 里执行（把 `<你的用户名>` 换成你的 GitHub 用户名）：

```powershell
cd D:\deepseek\java-game-collection

git init
git add .
git commit -m "feat: Java 期末项目 推箱子与五子棋（推箱子 + 五子棋 AI）"
git branch -M main
git remote add origin https://github.com/<你的用户名>/java-game-collection.git
git push -u origin main
```

第一次 `git push` 会弹出登录窗口（Git Credential Manager）：
选 `Sign in with your browser` → 浏览器里点授权 → 回到命令行等待上传完成。

### 2.5 检查

```powershell
git status          # 应该显示 working tree clean
git log --oneline   # 应该能看到刚才的提交
```

浏览器刷新仓库页面，应该能看到 README、源码和截图。

## 3. 建议的提交记录（课程要求"提交记录"）

本仓库按下面的顺序组织成 7 个提交（`git log --oneline` 可查看），GitHub 会按时间顺序展示：

| 顺序 | 提交内容 | 实际提交信息 |
|---|---|---|
| 1 | 仓库骨架、README、LICENSE、构建脚本、CI | `chore: 初始化仓库结构、构建脚本与项目说明` |
| 2 | 公共层（控制台/JSON/记录/统计） | `feat(core): 控制台 IO、JSON 持久化与统计公共层` |
| 3 | 推箱子（关卡/状态/BFS/交互） | `feat(sokoban): 推箱子关卡、状态机与 BFS 最短解` |
| 4 | 五子棋（棋盘/判胜/评估/AI） | `feat(gomoku): 五子棋棋盘、判胜与 α-β 剪枝 AI` |
| 5 | 主菜单与程序入口 | `feat(cli): 主菜单与游戏入口` |
| 6 | 自研测试框架（后续追加 ProjectInfoTest，共 61 个用例） | `test: 自研测试框架与 58 个用例（含坐标回归）` |
| 7 | 文档与真实运行截图 | `docs: 设计、算法、测试、实施日志与真实运行截图` |

> 之后如果继续修改代码，每完成一个功能就 `git add` + `git commit` + `git push`，提交记录会自然增长。
> 用 GitHub Desktop 的同学：每改一部分就在左下角写 Summary 然后 Commit，最后 Publish。

## 4. 常见问题

| 现象 | 原因与解决 |
|---|---|
| `git: 无法将"git"项识别为...` | Git 没装好或没重开窗口；重开 PowerShell 或重启电脑 |
| `Permission denied (publickey)` / 一直弹登录 | 让 Git Credential Manager 弹窗里完成浏览器登录；不要用密码，GitHub 早已不支持密码推送 |
| `error: remote origin already exists` | 执行 `git remote set-url origin https://github.com/<用户名>/java-game-collection.git` |
| `rejected (fetch first)` | 远程仓库不是空的（建仓库时勾了 README）；执行 `git pull --rebase origin main` 再 push，或删掉远程仓库重建空的 |
| 上传后中文乱码 | 截图/文档本身是 UTF-8；如果命令行看乱码，不影响 GitHub 网页显示 |
| 图片不显示 | 检查路径大小写与文件名是否和 README 里一致（Linux 上区分大小写） |
| 仓库里出现 `out/`、`dist/`、`data/` | `.gitignore` 已排除，正常不会上传；若已误传：`git rm -r --cached out dist data` 后重新提交 |
| 想改仓库为私有/公开 | GitHub 网页 → Settings → 最下方 Danger Zone → Change visibility |

## 5. 上传后必须检查的 5 件事

- [ ] 仓库首页 README 正常显示，目录锚点可点
- [ ] `docs/images/` 下 6 张截图能打开（README 里的图能显示）
- [ ] 没有 `out/`、`dist/`、`data/` 目录
- [ ] `LICENSE` 显示 MIT，作者名正确（可改成你的真名）
- [ ] 提交记录 ≥ 1 条，且提交者是你自己的 GitHub 账号

## 6. 之后怎么更新

```powershell
git add .
git commit -m "docs: 更新 AI 使用说明与代码导读"
git push
```

用 GitHub Desktop 的话：改完文件 → 左下角写 Summary → Commit → 右上角 Push origin。

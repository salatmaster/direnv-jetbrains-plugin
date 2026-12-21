---
name: Bug report
about: Something does not work as described
labels: bug
---

**What happened, and what did you expect instead?**

**Environment**
- IDE and build number (Help → About):
- Plugin version:
- OS, and whether the project is on WSL or a remote host:
- `direnv version`:

**Your `.envrc` setup**
Which direnv features are involved — plain exports, `use flake`, devbox, `load_dotenv`?
Please do not paste secrets; the shape of the file is what matters.

**Where the environment was missing**
Run configuration, terminal, build, Gradle sync, indexing, something else?

**Relevant log output**
Help → Show Log in Finder/Explorer. This plugin's own lines (`io.github.salatmaster.direnv`) never
include variable values, **but IntelliJ's `LocalTerminalDirectRunner` logs terminal environment
diffs (including values) at INFO level in `idea.log`** whenever terminal injection is enabled.
Share only the relevant lines and check for secrets before pasting.

# GitFlow versus Trunk-Based Development

## Recommendation: Trunk-based development for weekly pricing releases
1. Short-lived feature branches reduce long-lived divergence and merge complexity.
2. Small pull requests and automated tests provide continuous feedback.
3. A frequently integrated main branch supports frequent releases and quick rollback.

GitFlow can fit teams maintaining multiple supported release versions with less frequent releases, but its additional branch types and merge coordination can slow weekly delivery.

Use `git revert` to undo a commit already shared with teammates. Use reset for local unpublished history only; rewriting shared history can disrupt collaborators.

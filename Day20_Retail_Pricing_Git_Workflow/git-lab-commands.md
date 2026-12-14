# Day 20 – Git Lab Commands (Windows)

## 1. Initialise and create at least five meaningful commits
```powershell
git init
git config user.name "Your Name"
git config user.email "your-linked-github-email"
git add .gitignore
git commit -m "chore: add Java gitignore"
git add pricing/PriceCalculator.java
git commit -m "feat: add festive price calculation"
git add review
git commit -m "docs: add pull request review checklist"
git add conflict-simulation
git commit -m "test: add merge conflict exercise"
git add README.md
git commit -m "docs: explain retail pricing git lab"
```

## 2. Fork and configure upstream
Fork in GitHub UI, clone your fork, then:
```powershell
git remote add upstream https://github.com/Harishini03/Hexaware-Java-Foundation-Training-2027.git
git fetch upstream
git switch main
git merge upstream/main
git push origin main
```

## 3. Feature branch and pull request
```powershell
git switch -c feature/festive-discount
# edit code and tests
git add .
git commit -m "feat: validate festive discount rule"
git push -u origin feature/festive-discount
```
Create the PR in GitHub UI and include behavior, tests and risks. Ask a peer to review; use the checklist in review/code-review-checklist.md.

## 4. Three-file conflict
Create two branches from one base. In each branch, copy the corresponding branch-a or branch-b versions into the three working files. Commit each branch, merge one into the other, resolve markers, then:
```powershell
git add .
git commit -m "fix: resolve pricing release conflicts"
```

## 5. Stash, cherry-pick and bisect
```powershell
git stash push -m "unfinished pricing change"
# switch to main, make and commit urgent hotfix
git stash pop
git log --oneline
git cherry-pick COMMIT_SHA
git bisect start
git bisect bad
git bisect good KNOWN_GOOD_SHA
# test at each checkout, mark git bisect good or git bisect bad
git bisect reset
```
Bisect requires a reproducible failing test and known-good/bad commits.

## 6. Release and safe recovery
```powershell
git tag -a v1.0.0 -m "Retail pricing 1.0.0"
git push origin v1.0.0
git log --oneline --graph --decorate --all
git tag --list
git revert COMMIT_SHA
```
Use revert for a faulty commit already shared with others: it creates a new inverse commit and preserves history. Avoid resetting shared branches.

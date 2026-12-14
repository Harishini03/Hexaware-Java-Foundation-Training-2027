# Three-file Merge Conflict Simulation

To practise locally, create two branches from the same base and edit the same marked line in each of these three files:
- `pricing-rule.txt`
- `release-note.txt`
- `test-expectation.txt`

Merge one branch into the other. Git should mark conflicts. Resolve each file by retaining the correct business rule, then run `git add` and `git commit`.

The `branch-a` and `branch-b` subfolders contain the competing versions to copy into the working tree during the exercise.

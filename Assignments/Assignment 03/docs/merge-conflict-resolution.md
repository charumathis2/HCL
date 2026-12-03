# Merge Conflict Resolution

## 1. Objective
To understand how Git handles merge conflicts when two branches modify the same line in a file.

## 2. Branches Used
- master
- feature/conflict-demo

## 3. Cause of Conflict
Both branches modified the same Project Status line in README.md with different values.

## 4. Conflict Resolution
Git could not automatically merge the changes and displayed a merge conflict.

The conflict was resolved manually by keeping the final status:

`Project Status: Final version after merge conflict resolution`

The conflict markers were removed.

## 5. Commands Used
```bash
git switch -c feature/conflict-demo
git switch master
git merge feature/conflict-demo
git add README.md
git commit -m "Resolve README merge conflict"
```

## 6. Learning Outcome
Learned how to create, identify, and resolve merge conflicts using Git.

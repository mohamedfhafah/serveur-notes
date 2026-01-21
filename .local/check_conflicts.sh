#!/bin/bash

echo "🔍 Checking merge conflicts for MRs !7 to !12..."
echo ""

branches=(
    "15-creation-interface-appcontroller"
    "16-implementation-concrete-appcontroller"
    "17-interfaces-web-view-route-handler"
    "18-implementation-concrete-webview"
    "19-implementation-route-handlers"
    "20-refactoring-main"
)

mr_numbers=(7 8 9 10 11 12)

for i in "${!branches[@]}"; do
    branch="${branches[$i]}"
    mr="${mr_numbers[$i]}"
    echo "--- MR !$mr: origin/$branch ---"
    
    # Try to merge without committing
    git merge --no-commit --no-ff "origin/$branch" 2>/dev/null
    
    if [ $? -eq 0 ]; then
        echo "✅ No conflicts"
    else
        # Check if there are conflicts
        conflicts=$(git diff --name-only --diff-filter=U 2>/dev/null)
        if [ -n "$conflicts" ]; then
            echo "🔴 CONFLICTS in:"
            echo "$conflicts" | sed 's/^/   - /'
        else
            echo "⚠️  Merge failed (unknown reason)"
        fi
    fi
    
    # Abort the merge
    git merge --abort 2>/dev/null
    echo ""
done

import requests
import sys

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
ISSUE_IID = 18
SOURCE_BRANCH = "18-implementation-concrete-webview"
MR_TITLE = "Resolve \"Implémentation ConcreteWebView\""

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def finalize_issue_18():
    print(f"🚀 Processing Issue #{ISSUE_IID}...")
    
    url_issue = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{ISSUE_IID}"
    
    # 1. Update Checkboxes & Label & Close
    resp_get = requests.get(url_issue, headers=HEADERS)
    if resp_get.status_code == 200:
        issue_data = resp_get.json()
        
        # Checkboxes
        description = issue_data.get('description', '')
        new_description = description.replace("[ ]", "[x]")
        
        # Labels
        current_labels = issue_data.get('labels', [])
        new_labels = [l for l in current_labels if not l.startswith('status::')]
        new_labels.append('status::done')
        
        data_update = {
            "description": new_description,
            "labels": ",".join(new_labels),
            "state_event": "close"
        }
        
        resp_put = requests.put(url_issue, headers=HEADERS, json=data_update)
        if resp_put.status_code == 200:
            print(f"✅ Issue updated (Checkboxes + Label 'Done' + Closed)")
        else:
            print(f"❌ Failed to update issue: {resp_put.text}")
    else:
        print(f"❌ Failed to get issue: {resp_get.text}")

    # 2. Create Merge Request
    url_mr = f"{GITLAB_URL}/projects/{PROJECT_ID}/merge_requests"
    data_mr = {
        "source_branch": SOURCE_BRANCH,
        "target_branch": "main",
        "title": MR_TITLE,
        "description": f"Closes #{ISSUE_IID}\n\nImplemented ConcreteWebView with Javalin and JTE configuration.",
        "remove_source_branch": True
    }
    
    resp_mr = requests.post(url_mr, headers=HEADERS, json=data_mr)
    if resp_mr.status_code == 201:
        mr_url = resp_mr.json().get('web_url')
        print(f"✅ Merge Request created: {mr_url}")
    elif resp_mr.status_code == 409:
        print("⚠️ Merge Request already exists.")
    else:
        print(f"❌ Failed to create MR: {resp_mr.text}")

if __name__ == "__main__":
    finalize_issue_18()

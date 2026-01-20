import requests
import sys

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def finalize_issue(issue_iid, source_branch, title):
    print(f"🚀 Processing Issue #{issue_iid}...")
    
    # 1. Update Label to status::done
    url_issue = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{issue_iid}"
    resp_get = requests.get(url_issue, headers=HEADERS)
    if resp_get.status_code == 200:
        current_labels = resp_get.json().get('labels', [])
        # Remove status::doing or status::to do, add status::done
        new_labels = [l for l in current_labels if not l.startswith('status::')]
        new_labels.append('status::done')
        
        data_label = {"labels": ",".join(new_labels)}
        resp_put = requests.put(url_issue, headers=HEADERS, json=data_label)
        if resp_put.status_code == 200:
            print(f"✅ Label updated to 'status::done'")
        else:
            print(f"❌ Failed to update label: {resp_put.text}")
    else:
        print(f"❌ Failed to find issue: {resp_get.text}")

    # 2. Create Merge Request
    url_mr = f"{GITLAB_URL}/projects/{PROJECT_ID}/merge_requests"
    data_mr = {
        "source_branch": source_branch,
        "target_branch": "main",
        "title": f"Resolve \"{title}\"",
        "description": f"Closes #{issue_iid}",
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
    # Issue 15
    finalize_issue(15, "15-creation-interface-appcontroller", "Creation Interface AppController")

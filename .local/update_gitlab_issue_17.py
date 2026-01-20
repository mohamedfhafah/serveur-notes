import requests
import sys

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
ISSUE_IID = 17

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def update_issue_label():
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{ISSUE_IID}"
    
    resp_get = requests.get(url, headers=HEADERS)
    if resp_get.status_code != 200:
        print(f"❌ Failed to get issue {ISSUE_IID}")
        return

    current_labels = resp_get.json().get('labels', [])
    new_labels = [l for l in current_labels if not l.startswith('status::')]
    new_labels.append('status::doing')
    
    data = {
        "labels": ",".join(new_labels)
    }
    
    response = requests.put(url, headers=HEADERS, json=data)
    if response.status_code == 200:
        print(f"✅ Issue #{ISSUE_IID} label updated to 'status::doing'")
    else:
        print(f"❌ Error updating issue label: {response.status_code} - {response.text}")

if __name__ == "__main__":
    update_issue_label()

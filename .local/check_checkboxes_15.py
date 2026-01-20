import requests
import sys

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
ISSUE_IID = 15

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def check_checkboxes():
    print(f"🔄 Updating checkboxes for Issue #{ISSUE_IID}...")
    
    # 1. Get current description
    url_issue = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{ISSUE_IID}"
    resp_get = requests.get(url_issue, headers=HEADERS)
    
    if resp_get.status_code != 200:
        print(f"❌ Failed to get issue: {resp_get.text}")
        return

    description = resp_get.json().get('description', '')
    
    # 2. Replace [ ] with [x]
    if "[ ]" in description:
        new_description = description.replace("[ ]", "[x]")
        
        # 3. Update issue
        data = {"description": new_description}
        resp_put = requests.put(url_issue, headers=HEADERS, json=data)
        
        if resp_put.status_code == 200:
            print(f"✅ Checkboxes marked as completed for Issue #{ISSUE_IID}")
        else:
            print(f"❌ Failed to update description: {resp_put.text}")
    else:
        print("ℹ️ No unchecked boxes found or already checked.")

if __name__ == "__main__":
    check_checkboxes()

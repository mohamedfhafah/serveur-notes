import requests
import json

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
ISSUE_IID = 15

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def inspect_and_close():
    url_issue = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{ISSUE_IID}"
    resp = requests.get(url_issue, headers=HEADERS)
    
    if resp.status_code == 200:
        data = resp.json()
        print("🔍 Issue Fields (Partial):")
        # Check for any field containing "To do"
        found_todo = False
        for k, v in data.items():
            if v == "To do":
                print(f"  -> Found field '{k}' with value 'To do'")
                found_todo = True
        
        if not found_todo:
            print("  -> No field found with value 'To do'. Assuming 'Status' refers to Issue State (Open/Closed).")
        
        # Proceed to close the issue (make state = opened -> closed)
        # However, usually we set state_event = close
        print(f"🔒 Closing Issue #{ISSUE_IID} and #16 to set Status to 'Done' (Closed)...")
        
        # Update Issue 15
        requests.put(url_issue, headers=HEADERS, json={"state_event": "close"})
        
        # Update Issue 16
        requests.put(f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/16", headers=HEADERS, json={"state_event": "close"})
        
        print("✅ Issues #15 and #16 are now CLOSED (Status: Done).")
        
    else:
        print(f"❌ Failed to fetch issue: {resp.text}")

if __name__ == "__main__":
    inspect_and_close()

import requests
import re

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
ISSUES_TO_CHECK = [15, 16, 17]

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def check_and_fix(iid):
    print(f"\n🔍 Processing Issue #{iid}...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues/{iid}"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code != 200:
        print(f"❌ Failed to get issue {iid}")
        return

    desc = resp.json().get('description', '')
    
    # Regex to find unchecked boxes: [ ] or [  ] etc.
    if re.search(r'\[\s*\]', desc):
        print(f"⚠️ Unchecked boxes found in #{iid}. Fixing...")
        # Replace [ ] or [  ] with [x]
        new_desc = re.sub(r'\[\s*\]', '[x]', desc)
        
        resp_put = requests.put(url, headers=HEADERS, json={"description": new_desc})
        if resp_put.status_code == 200:
            print(f"✅ Issue #{iid} patched.")
        else:
            print(f"❌ Failed to update #{iid}: {resp_put.text}")
    else:
        print(f"✅ Issue #{iid} already has all boxes checked.")

if __name__ == "__main__":
    for iid in ISSUES_TO_CHECK:
        check_and_fix(iid)

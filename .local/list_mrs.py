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

def list_mrs():
    print(f"🔍 Listing Merge Requests for Project {PROJECT_ID}...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/merge_requests?state=opened"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code == 200:
        mrs = resp.json()
        found = False
        for mr in mrs:
            print(f"- MR #{mr['iid']}: {mr['title']} (Source: {mr['source_branch']}, Author: {mr['author']['name']})")
            if "sami" in mr['author']['name'].lower() or "samy" in mr['author']['name'].lower() or "deme" in mr['source_branch'].lower():
                found = True
                print(f"  -> FOUND SAMI'S MR! ID: {mr['iid']}")
        if not found:
            print("❌ No open MR found matching 'Sami' or branch 'Deme_Samy'.")
    else:
        print(f"❌ Failed to list MRs: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    list_mrs()

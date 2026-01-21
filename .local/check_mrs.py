import requests

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN
}

def list_mrs():
    print(f"🔍 Listing all Merge Requests for Project {PROJECT_ID}...\n")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/merge_requests?state=all&per_page=20"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code == 200:
        mrs = resp.json()
        for mr in mrs:
            status = "✅ Merged" if mr['state'] == 'merged' else ("🔴 Closed" if mr['state'] == 'closed' else "🟡 Open")
            print(f"MR !{mr['iid']}: {mr['title'][:60]}...")
            print(f"   Source: {mr['source_branch']}")
            print(f"   Target: {mr['target_branch']}")
            print(f"   Status: {status}")
            print(f"   Author: {mr['author']['name']}")
            print(f"   URL: {mr['web_url']}")
            print()
    else:
        print(f"❌ Failed: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    list_mrs()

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

def list_wikis():
    print(f"🔍 Listing wikis for Project {PROJECT_ID}...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code == 200:
        wikis = resp.json()
        for wiki in wikis:
            print(f"- Slug: {wiki['slug']}, Title: {wiki['title']}")
    else:
        print(f"❌ Failed to list wikis: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    list_wikis()

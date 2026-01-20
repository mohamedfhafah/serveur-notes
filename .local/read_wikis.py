import requests
import sys

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139
WIKIS_TO_READ = ["Architecture", "API-Routes", "Diagramme-de-Classes"]

HEADERS = {
    "PRIVATE-TOKEN": TOKEN,
    "Content-Type": "application/json"
}

def read_wiki(slug):
    print(f"\n📄 Reading Wiki: {slug}...")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/wikis/{slug}"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code == 200:
        content = resp.json().get('content', '')
        print("----- CONTENT START -----")
        print(content)
        print("----- CONTENT END -----")
    else:
        print(f"❌ Failed to read wiki {slug}: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    for slug in WIKIS_TO_READ:
        read_wiki(slug)

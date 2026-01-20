import requests

# Configuration
GITLAB_URL = "https://etulab.univ-amu.fr/api/v4"
TOKEN = "glpat-EogooxEc3AYfX03_7IqVNW86MQp1OjFyeQk.01.0z07rz3zg"
PROJECT_ID = 20139

HEADERS = {
    "PRIVATE-TOKEN": TOKEN
}

def list_all_issues():
    print(f"🔍 Listing all issues for Project {PROJECT_ID}...\n")
    url = f"{GITLAB_URL}/projects/{PROJECT_ID}/issues?state=all&per_page=50"
    
    resp = requests.get(url, headers=HEADERS)
    if resp.status_code == 200:
        issues = resp.json()
        for issue in issues:
            assignees = [a['name'] for a in issue.get('assignees', [])] if issue.get('assignees') else ['Non assigné']
            labels = issue.get('labels', [])
            print(f"Issue #{issue['iid']}: {issue['title']}")
            print(f"   Assigné à: {', '.join(assignees)}")
            print(f"   Labels: {', '.join(labels) if labels else 'Aucun'}")
            print(f"   État: {issue['state']}")
            print()
    else:
        print(f"❌ Failed: {resp.status_code} - {resp.text}")

if __name__ == "__main__":
    list_all_issues()

#!/usr/bin/.env python3
import json
import sys

if len(sys.argv) != 4:
    print(f"Usage: {sys.argv[0]} <file1.json> <file2.json> <output.json>")
    sys.exit(1)

file1, file2, output_file = sys.argv[1], sys.argv[2], sys.argv[3]

# load both JSON files
with open(file1, 'r', encoding='utf-8') as f:
    data1 = json.load(f)

with open(file2, 'r', encoding='utf-8') as f:
    data2 = json.load(f)

# merge users
users1 = data1.get('users', [])
users2 = data2.get('users', [])

# combine and remove duplicates by username
seen = set()
merged_users = []
for user in users1 + users2:
    username = user.get('username')
    if username and username not in seen:
        merged_users.append(user)
        seen.add(username)

# keep other realm data from the first file, replace users with merged list
data1['users'] = merged_users

with open(output_file, 'w', encoding='utf-8') as f:
    json.dump(data1, f, indent=2)

print(f"✓ Merge successful! Users in merged realm:")
for user in merged_users:
    print(f"  - {user['username']}")

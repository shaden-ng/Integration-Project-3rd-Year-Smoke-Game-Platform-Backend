
# Make your changes first then (how to export realm with users):
cd to ./infrastructure
### export realm with users to a json file (first it's saved in keycloak tmp folder then you need to copy it to a directory)
docker exec gameplatform-idp_keycloak-1 /opt/keycloak/bin/kc.sh export --realm smoke --file /tmp/smoke-realm-export.json --users same_file

docker cp gameplatform-idp_keycloak-1:/tmp/smoke-realm-export.json "./keycloak/export/smoke-realm-export-$(Get-Date -Format 'yyyyMMdd-HHmmss').json"

### you need to rename the export file smoke-realm-export

### -skip if not needed- if someone else has users you don't have -> merge them together (first your export then theirs as parameters!) (you also might need to install python)
python ./keycloak/scripts/merge_users.py keycloak/export/smoke-realm-export-20251231-005835.json keycloak/import/smoke-realm-export.json keycloak/merge/smoke-realm-export.json

### merge -> import
then drag merged file or exported file into import folder and you're set

### Delete -> you need to delete the realm before you can import the new users (make sure you have a backup, probably in the export folder)
Delete the realm manually in keycloak

### Then run docker compose down -> docker compose up -d
And you should be set!

### Author: coldasfire
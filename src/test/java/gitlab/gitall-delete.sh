#!/bin/bash
export private_token=YOUR_PRIVATE_TOKEN
export project_id=20
curl -X "DELETE" "http://YOUR_GITLAB_HOST/api/v4/projects/${project_id}?private_token=${private_token}"

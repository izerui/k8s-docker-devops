#!/bin/bash
# 定义新旧仓库地址
export old_git_host="http://YOUR_USERNAME:YOUR_PASSWORD@YOUR_OLD_GITLAB_HOST"
export new_git_host="http://YOUR_USERNAME:YOUR_PASSWORD@YOUR_NEW_GITLAB_HOST"

# 从文件读取要迁移的仓库列表
c=0
for line in `cat projects.txt`
do  projects[$c]=$line
  ((c++))
done

# 开始逐个迁移
for project in "${projects[@]}" ; do
    group=${project%/*}     # platform
    prj=${project#*/}   # admin-server.git
    echo "${prj}..."
    if [ ! -d "${prj}" ]; then
      git clone --bare ${old_git_host}/${project}
    fi
    cd ${prj}
    git push --mirror ${new_git_host}/${project}
    cd ..
    rm -rf ${prj}
    echo "-------------------------------------------------------------> ${project}"  同步完成
    echo ""
done

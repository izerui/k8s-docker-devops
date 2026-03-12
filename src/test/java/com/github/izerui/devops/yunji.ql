// 参考：https://www.jianshu.com/p/237a0c5ad9fa

use admin
db.createUser({
  user: 'admin',  // 用户名
  pwd: 'Root.1234',  // 密码
  roles:[{
    role: 'root',  // 角色
    db: 'admin'  // 数据库
  }]
})

use bboss
db.getSiblingDB("bboss").dropUser("bboss")
db.createUser(
   {
     user: "bboss",
     pwd: "d$OFfy#fce!",
     roles: [{"role":"readWrite","db":"bboss"}],
   }
)

use bulletin
db.getSiblingDB("bulletin").dropUser("bulletin")
db.createUser(
   {
     user: "bulletin",
     pwd: "PFd!bbu3R1r",
     roles: [{"role":"readWrite","db":"bulletin"}],
   }
)

use code2
db.getSiblingDB("code2").dropUser("code2")
db.createUser(
   {
     user: "code2",
     pwd: "Bd2lRhcpUEr",
     roles: [{"role":"readWrite","db":"code2"}],
   }
)

use config
db.getSiblingDB("config").dropUser("config")
db.createUser(
   {
     user: "config",
     pwd: "L961GAkKqVA",
     roles: [{"role":"readWrite","db":"config"}],
   }
)

use crm
db.getSiblingDB("crm").dropUser("crm")
db.createUser(
   {
     user: "crm",
     pwd: "dQ$FwlnVx1P",
     roles: [{"role":"readWrite","db":"crm"}],
   }
)

use customer-relation-management
db.getSiblingDB("customer-relation-management").dropUser("customer-relation-management")
db.createUser(
   {
     user: "customer-relation-management",
     pwd: "xD4w18qf0YA",
     roles: [{"role":"readWrite","db":"customer-relation-management"}],
   }
)

use development
db.getSiblingDB("development").dropUser("development")
db.createUser(
   {
     user: "development",
     pwd: "UquGYG5iTaa",
     roles: [{"role":"readWrite","db":"development"}],
   }
)

use documentary_note
db.getSiblingDB("documentary_note").dropUser("documentary_note")
db.createUser(
   {
     user: "documentary_note",
     pwd: "a7NEQ9xNZ@i",
     roles: [{"role":"readWrite","db":"documentary_note"}],
   }
)

use file_template
db.getSiblingDB("file_template").dropUser("file_template")
db.createUser(
   {
     user: "file_template",
     pwd: "R0FsAm5Hdne",
     roles: [{"role":"readWrite","db":"file_template"}],
   }
)

use hr
db.getSiblingDB("hr").dropUser("hr")
db.createUser(
   {
     user: "hr",
     pwd: "$zyST5SrCrN",
     roles: [{"role":"readWrite","db":"hr"}],
   }
)

use mail-center
db.getSiblingDB("mail-center").dropUser("mail-center")
db.createUser(
   {
     user: "mail-center",
     pwd: "Zc%4bsVcPHT",
     roles: [{"role":"readWrite","db":"mail-center"}],
   }
)

use message
db.getSiblingDB("message").dropUser("message")
db.createUser(
   {
     user: "message",
     pwd: "@rw7eKeCJ3x",
     roles: [{"role":"readWrite","db":"message"}],
   }
)

use process
db.getSiblingDB("process").dropUser("process")
db.createUser(
   {
     user: "process",
     pwd: "q#ouJ$TUEhD",
     roles: [{"role":"readWrite","db":"process"}],
   }
)

use proofing
db.getSiblingDB("proofing").dropUser("proofing")
db.createUser(
   {
     user: "proofing",
     pwd: "FVK5Hm7y4rE",
     roles: [{"role":"readWrite","db":"proofing"}],
   }
)

use purchase_note
db.getSiblingDB("purchase_note").dropUser("purchase_note")
db.createUser(
   {
     user: "purchase_note",
     pwd: "Gb#N6HZz$0u",
     roles: [{"role":"readWrite","db":"purchase_note"}],
   }
)

use rbac
db.getSiblingDB("rbac").dropUser("rbac")
db.createUser(
   {
     user: "rbac",
     pwd: "NzapY9pF3Pd",
     roles: [{"role":"readWrite","db":"rbac"}],
   }
)

use sale
db.getSiblingDB("sale").dropUser("sale")
db.createUser(
   {
     user: "sale",
     pwd: "eDbTayAYU9t",
     roles: [{"role":"readWrite","db":"sale"}],
   }
)

use warehouse
db.getSiblingDB("warehouse").dropUser("warehouse")
db.createUser(
   {
     user: "warehouse",
     pwd: "$LOpfU#SWA2",
     roles: [{"role":"readWrite","db":"warehouse"}],
   }
)

use yeepay
db.getSiblingDB("yeepay").dropUser("yeepay")
db.createUser(
   {
     user: "yeepay",
     pwd: "mRRzH$afXX0",
     roles: [{"role":"readWrite","db":"yeepay"}],
   }
)

bboss        d$OFfy#fce!
bulletin        PFd!bbu3R1r
code2        Bd2lRhcpUEr
config        L961GAkKqVA
crm        dQ$FwlnVx1P
customer-relation-management        xD4w18qf0YA
development        UquGYG5iTaa
documentary_note        a7NEQ9xNZ@i
file_template        R0FsAm5Hdne
hr        $zyST5SrCrN
mail-center        Zc%4bsVcPHT
message        @rw7eKeCJ3x
process        q#ouJ$TUEhD
proofing        FVK5Hm7y4rE
purchase_note        Gb#N6HZz$0u
rbac        NzapY9pF3Pd
sale        eDbTayAYU9t
warehouse        $LOpfU#SWA2
yeepay        mRRzH$afXX0

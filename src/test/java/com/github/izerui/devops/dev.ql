// 参考：https://www.jianshu.com/p/237a0c5ad9fa

use admin
db.createUser({
  user: 'admin',  // 用户名
  pwd: '123456',  // 密码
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
     pwd: "lajPniUI84k",
     roles: [{"role":"readWrite","db":"bboss"}],
   }
)

use bulletin
db.getSiblingDB("bulletin").dropUser("bulletin")
db.createUser(
   {
     user: "bulletin",
     pwd: "mpnGMSYJtnO",
     roles: [{"role":"readWrite","db":"bulletin"}],
   }
)

use code2
db.getSiblingDB("code2").dropUser("code2")
db.createUser(
   {
     user: "code2",
     pwd: "ZD0WWb5AaYi",
     roles: [{"role":"readWrite","db":"code2"}],
   }
)

use config
db.getSiblingDB("config").dropUser("config")
db.createUser(
   {
     user: "config",
     pwd: "IDIs9s4O6!g",
     roles: [{"role":"readWrite","db":"config"}],
   }
)

use crm
db.getSiblingDB("crm").dropUser("crm")
db.createUser(
   {
     user: "crm",
     pwd: "YKzzcWsSMco",
     roles: [{"role":"readWrite","db":"crm"}],
   }
)

use customer-relation-management
db.getSiblingDB("customer-relation-management").dropUser("customer-relation-management")
db.createUser(
   {
     user: "customer-relation-management",
     pwd: "jIjbpBh!S5c",
     roles: [{"role":"readWrite","db":"customer-relation-management"}],
   }
)

use development
db.getSiblingDB("development").dropUser("development")
db.createUser(
   {
     user: "development",
     pwd: "u$y#an%Vo%X",
     roles: [{"role":"readWrite","db":"development"}],
   }
)

use documentary_note
db.getSiblingDB("documentary_note").dropUser("documentary_note")
db.createUser(
   {
     user: "documentary_note",
     pwd: "4mN$!wH6AHy",
     roles: [{"role":"readWrite","db":"documentary_note"}],
   }
)

use file_template
db.getSiblingDB("file_template").dropUser("file_template")
db.createUser(
   {
     user: "file_template",
     pwd: "FWC7aU%nU@i",
     roles: [{"role":"readWrite","db":"file_template"}],
   }
)

use hr
db.getSiblingDB("hr").dropUser("hr")
db.createUser(
   {
     user: "hr",
     pwd: "jg1ONsIERIf",
     roles: [{"role":"readWrite","db":"hr"}],
   }
)

use mail-center
db.getSiblingDB("mail-center").dropUser("mail-center")
db.createUser(
   {
     user: "mail-center",
     pwd: "uqnUCMB36$p",
     roles: [{"role":"readWrite","db":"mail-center"}],
   }
)

use message
db.getSiblingDB("message").dropUser("message")
db.createUser(
   {
     user: "message",
     pwd: "1sjE1%fAWxv",
     roles: [{"role":"readWrite","db":"message"}],
   }
)

use process
db.getSiblingDB("process").dropUser("process")
db.createUser(
   {
     user: "process",
     pwd: "KCxg%AlvQ@9",
     roles: [{"role":"readWrite","db":"process"}],
   }
)

use proofing
db.getSiblingDB("proofing").dropUser("proofing")
db.createUser(
   {
     user: "proofing",
     pwd: "1CgCxm$2PkN",
     roles: [{"role":"readWrite","db":"proofing"}],
   }
)

use purchase_note
db.getSiblingDB("purchase_note").dropUser("purchase_note")
db.createUser(
   {
     user: "purchase_note",
     pwd: "dAo7rNCVdXC",
     roles: [{"role":"readWrite","db":"purchase_note"}],
   }
)

use rbac
db.getSiblingDB("rbac").dropUser("rbac")
db.createUser(
   {
     user: "rbac",
     pwd: "vY@z3S!wFij",
     roles: [{"role":"readWrite","db":"rbac"}],
   }
)

use sale
db.getSiblingDB("sale").dropUser("sale")
db.createUser(
   {
     user: "sale",
     pwd: "4@GlKr5%o7d",
     roles: [{"role":"readWrite","db":"sale"}],
   }
)

use warehouse
db.getSiblingDB("warehouse").dropUser("warehouse")
db.createUser(
   {
     user: "warehouse",
     pwd: "9Wh54QYW%qy",
     roles: [{"role":"readWrite","db":"warehouse"}],
   }
)

use yeepay
db.getSiblingDB("yeepay").dropUser("yeepay")
db.createUser(
   {
     user: "yeepay",
     pwd: "W07B0fBcwV3",
     roles: [{"role":"readWrite","db":"yeepay"}],
   }
)

bboss        lajPniUI84k
bulletin        mpnGMSYJtnO
code2        ZD0WWb5AaYi
config        IDIs9s4O6!g
crm        YKzzcWsSMco
customer-relation-management        jIjbpBh!S5c
development        u$y#an%Vo%X
documentary_note        4mN$!wH6AHy
file_template        FWC7aU%nU@i
hr        jg1ONsIERIf
mail-center        uqnUCMB36$p
message        1sjE1%fAWxv
process        KCxg%AlvQ@9
proofing        1CgCxm$2PkN
purchase_note        dAo7rNCVdXC
rbac        vY@z3S!wFij
sale        4@GlKr5%o7d
warehouse        9Wh54QYW%qy
yeepay        W07B0fBcwV3

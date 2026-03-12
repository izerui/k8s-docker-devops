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
     pwd: "ZfScmbr20td",
     roles: [{"role":"readWrite","db":"bboss"}],
   }
)

use bulletin
db.getSiblingDB("bulletin").dropUser("bulletin")
db.createUser(
   {
     user: "bulletin",
     pwd: "QabBk9d2OlJ",
     roles: [{"role":"readWrite","db":"bulletin"}],
   }
)

use code2
db.getSiblingDB("code2").dropUser("code2")
db.createUser(
   {
     user: "code2",
     pwd: "W$Ga!rANR9X",
     roles: [{"role":"readWrite","db":"code2"}],
   }
)

use config
db.getSiblingDB("config").dropUser("config")
db.createUser(
   {
     user: "config",
     pwd: "hu%btMSF$Bv",
     roles: [{"role":"readWrite","db":"config"}],
   }
)

use crm
db.getSiblingDB("crm").dropUser("crm")
db.createUser(
   {
     user: "crm",
     pwd: "TrijCOjiN2g",
     roles: [{"role":"readWrite","db":"crm"}],
   }
)

use customer-relation-management
db.getSiblingDB("customer-relation-management").dropUser("customer-relation-management")
db.createUser(
   {
     user: "customer-relation-management",
     pwd: "N8wQjWpqSsi",
     roles: [{"role":"readWrite","db":"customer-relation-management"}],
   }
)

use development
db.getSiblingDB("development").dropUser("development")
db.createUser(
   {
     user: "development",
     pwd: "1GOXVYEGgs0",
     roles: [{"role":"readWrite","db":"development"}],
   }
)

use documentary_note
db.getSiblingDB("documentary_note").dropUser("documentary_note")
db.createUser(
   {
     user: "documentary_note",
     pwd: "rU!8RU2wTo%",
     roles: [{"role":"readWrite","db":"documentary_note"}],
   }
)

use file_template
db.getSiblingDB("file_template").dropUser("file_template")
db.createUser(
   {
     user: "file_template",
     pwd: "1jK5%vpUbfb",
     roles: [{"role":"readWrite","db":"file_template"}],
   }
)

use hr
db.getSiblingDB("hr").dropUser("hr")
db.createUser(
   {
     user: "hr",
     pwd: "O#uDC5lQQXc",
     roles: [{"role":"readWrite","db":"hr"}],
   }
)

use mail-center
db.getSiblingDB("mail-center").dropUser("mail-center")
db.createUser(
   {
     user: "mail-center",
     pwd: "JI2#YR7SqIi",
     roles: [{"role":"readWrite","db":"mail-center"}],
   }
)

use message
db.getSiblingDB("message").dropUser("message")
db.createUser(
   {
     user: "message",
     pwd: "8eRn0nMOOaV",
     roles: [{"role":"readWrite","db":"message"}],
   }
)

use process
db.getSiblingDB("process").dropUser("process")
db.createUser(
   {
     user: "process",
     pwd: "CpJRd2q0seN",
     roles: [{"role":"readWrite","db":"process"}],
   }
)

use proofing
db.getSiblingDB("proofing").dropUser("proofing")
db.createUser(
   {
     user: "proofing",
     pwd: "a1F4Yh27FmI",
     roles: [{"role":"readWrite","db":"proofing"}],
   }
)

use purchase_note
db.getSiblingDB("purchase_note").dropUser("purchase_note")
db.createUser(
   {
     user: "purchase_note",
     pwd: "ras0uvtH6rS",
     roles: [{"role":"readWrite","db":"purchase_note"}],
   }
)

use rbac
db.getSiblingDB("rbac").dropUser("rbac")
db.createUser(
   {
     user: "rbac",
     pwd: "bpnVBMrPc@z",
     roles: [{"role":"readWrite","db":"rbac"}],
   }
)

use sale
db.getSiblingDB("sale").dropUser("sale")
db.createUser(
   {
     user: "sale",
     pwd: "PmdYxe5zVBs",
     roles: [{"role":"readWrite","db":"sale"}],
   }
)

use warehouse
db.getSiblingDB("warehouse").dropUser("warehouse")
db.createUser(
   {
     user: "warehouse",
     pwd: "gnFlmfdzbUj",
     roles: [{"role":"readWrite","db":"warehouse"}],
   }
)

use yeepay
db.getSiblingDB("yeepay").dropUser("yeepay")
db.createUser(
   {
     user: "yeepay",
     pwd: "jr10qAbGgIf",
     roles: [{"role":"readWrite","db":"yeepay"}],
   }
)

bboss        ZfScmbr20td
bulletin        QabBk9d2OlJ
code2        W$Ga!rANR9X
config        hu%btMSF$Bv
crm        TrijCOjiN2g
customer-relation-management        N8wQjWpqSsi
development        1GOXVYEGgs0
documentary_note        rU!8RU2wTo%
file_template        1jK5%vpUbfb
hr        O#uDC5lQQXc
mail-center        JI2#YR7SqIi
message        8eRn0nMOOaV
process        CpJRd2q0seN
proofing        a1F4Yh27FmI
purchase_note        ras0uvtH6rS
rbac        bpnVBMrPc@z
sale        PmdYxe5zVBs
warehouse        gnFlmfdzbUj
yeepay        jr10qAbGgIf

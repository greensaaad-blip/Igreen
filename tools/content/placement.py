import sys; sys.path.insert(0, "tools/content")
from common import *
def P(id, kind, t): return {"id": id, "kind": kind, "turn": t}
items = [
 P("b1","speak",T("Hi, I'm Mark. What's your name?","قل له اسمك",["My name is Saad.","I'm Saad."],[["name","i am"]],["My name is ...","My name ...","name"])),
 P("b2","listen",T("Where are you from?","أجب: من مصر",["I'm from Egypt.","From Egypt."],[["egypt"]],["I'm from ...","From ...","Egypt"])),
 P("b3","meaning",T("The price is two thousand dollars per ton.","كرر السعر بالأرقام",["Two thousand dollars per ton.","2000 dollars a ton."],[["2000"],["dollars","dollar"]],["... thousand dollars per ton.","Two thousand ...","2000"])),
 P("b4","speak",T("Could you send me your WhatsApp number?","قل له إنك سترسله الآن",["Sure, I'll send it now.","Of course, I will send it now."],[["send"],["now"]],["Sure, I'll ... it now.","I'll send ...","now"])),
 P("l2a","speak",T("This is our fungicide.","اسأله عن المادة الفعالة",["What's the active ingredient?","What is the active ingredient?"],[["active ingredient"]],["What's the active ...?","What's the ...","active"])),
 P("l2b","listen",T("It's a seventy percent WG.","ما نوع التركيبة؟ قلها بالإنجليزي",["It's a WG.","WG."],[["wg"]],["It's a ...","It's ...","WG"])),
 P("l3a","speak",T("We can send a sample next week.","اطلب منه شهادة التحليل أيضاً",["Please send the certificate of analysis too.","Can you also send the COA?"],[["certificate of analysis","coa"]],["Please send the certificate of ... too.","Please send the ...","analysis"])),
 P("l3b","speak",T("The product is registered in Turkey and Pakistan.","اسأله: هل هو مسجل في مصر؟",["Is it registered in Egypt?","Is the product registered in Egypt?"],[["registered"],["egypt"]],["Is it ... in Egypt?","Is it registered ...","registered"])),
 P("l4a","speak",T("Our price is four dollars per kilo.","اطلب سعراً أفضل",["Can you give me a better price?","Is that your best price?"],[["better price","best price"]],["Can you give me a ... price?","Can you give me ...","better"])),
 P("l4b","listen",T("The minimum order is one full container.","اسأله: ما الحد الأدنى للطلبية؟ (أعد صياغة ما قاله)",["The minimum order is one container?","So the minimum is one container?"],[["minimum"],["container"]],["The minimum order is one ...?","The minimum ...","container"])),
 P("l5a","speak",T("We can't go lower than three eighty.","اقترح ثلاثمئة وستين دولاراً مقابل طلبية أكبر",["How about three hundred and sixty if we order more?","360 for a bigger order?"],[["360"],["more","bigger"]],["How about ... if we order more?","How about three hundred ...","sixty"])),
 P("l5b","speak",T("OK, three seventy is our final offer.","قل له إنك موافق",["OK, we agree.","Deal, we accept."],[["agree","accept","deal"]],["OK, we ...","OK ...","agree"])),
]
save("app/src/main/assets/content/placement.json", items)

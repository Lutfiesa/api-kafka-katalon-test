import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonSlurper

String configPath = "${RunConfiguration.getProjectDir()}/Include/config/test_config.json"
def config = new JsonSlurper().parse(new File(configPath))

String baseUrl = config.api.baseUrl
String createEndpoint = config.api.createEndpoint
String getEndpoint = config.api.getEndpoint

String uniqueTitle = "QA-Katalon-Payload-${System.currentTimeMillis()}"
String payloadBody = "Pengujian RESTful API producer dan consumer menggunakan Katalon"
int userId = 101


def createResponse = WS.callTestCase(null, null) 
def postResp = CustomKeywords.'apiHelper.ApiTestHelper.sendCreateRequest'(
    baseUrl, createEndpoint, uniqueTitle, payloadBody, userId
)
Map createdData = CustomKeywords.'apiHelper.ApiTestHelper.parseJsonResponse'(postResp)

assert createdData.title == uniqueTitle : "Title pada response POST tidak sepadan"
assert createdData.body == payloadBody : "Body pada response POST tidak sepadan"
assert createdData.userId == userId : "userId pada response POST tidak sepadan"

KeywordUtil.markPassed("Producer berjaya menghantar payload dengan title: ${uniqueTitle}")

def existingId = 1
Map fetchedData = CustomKeywords.'apiHelper.ApiTestHelper.sendGetAndValidate'(
    baseUrl, getEndpoint, existingId, null
)

assert fetchedData.id == existingId : "ID pada response GET tidak sepadan"
assert fetchedData.title?.toString()?.trim() : "Title pada response GET kosong"

KeywordUtil.markPassed("Consumer berjaya membaca dan mengesahkan response GET untuk id=${existingId}")
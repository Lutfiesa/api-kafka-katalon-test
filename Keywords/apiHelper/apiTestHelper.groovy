package apiHelper


import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonSlurper

class ApiTestHelper {

    @Keyword
    ResponseObject sendCreateRequest(String baseUrl, String endpoint, String title, String body, int userId) {
        KeywordUtil.logInfo("[API PRODUCER] Menghantar POST ke ${baseUrl}${endpoint}")
        def req = findTestObject('RestApi/CreateOrder_POST', [
            ('baseUrl') : baseUrl,
            ('endpoint'): endpoint,
            ('title')   : title,
            ('body')    : body,
            ('userId')  : userId
        ])
        ResponseObject response = WS.sendRequest(req)
        WS.verifyResponseStatusCode(response, 201)
        return response
    }

    @Keyword
    Map parseJsonResponse(ResponseObject response) {
        String rawText = response.getResponseText()
        KeywordUtil.logInfo("[API RESPONSE BODY] ${rawText}")
        def parsed = new JsonSlurper().parseText(rawText)
        assert parsed instanceof Map : "Response JSON bukan objek Map"
        return (Map) parsed
    }

    @Keyword
    Map sendGetAndValidate(String baseUrl, String endpoint, def resourceId, String expectedTitle = null) {
        KeywordUtil.logInfo("[API CONSUMER] Menghantar GET ke ${baseUrl}${endpoint}/${resourceId}")
        def req = findTestObject('RestApi/GetOrder_GET', [
            ('baseUrl') : baseUrl,
            ('endpoint'): endpoint,
            ('id')      : resourceId
        ])
        ResponseObject response = WS.sendRequest(req)
        WS.verifyResponseStatusCode(response, 200)

        Map bodyMap = parseJsonResponse(response)
        assert bodyMap.id != null : "Field 'id' tidak ditemui dalam response"

        if (expectedTitle != null) {
            assert bodyMap.title == expectedTitle : "Jangkaan title '${expectedTitle}', tetapi dapat '${bodyMap.title}'"
        }
        return bodyMap
    }
}

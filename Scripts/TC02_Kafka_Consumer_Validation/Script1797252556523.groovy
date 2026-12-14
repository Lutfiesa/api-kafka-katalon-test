import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import groovy.json.JsonSlurper

String configPath = "${RunConfiguration.getProjectDir()}/Include/config/test_config.json"
def config = new JsonSlurper().parse(new File(configPath))

def messages = CustomKeywords.'apiHelper.KafkaConsumerHelper.consumeMessages'(
	config.kafka.bootstrapServers as String,
	config.kafka.topic as String,
	config.kafka.groupId as String,
	config.kafka.pollTimeoutMs as long,
	config.kafka.maxPolls as int
)

assert messages != null && !messages.isEmpty() : "Tiada mesej diterima daripada topic Kafka '${config.kafka.topic}'"

def firstMessage = messages[0]
assert firstMessage.rawValue != null && !firstMessage.rawValue.toString().trim().isEmpty() : "Nilai mesej Kafka kosong"

if (firstMessage.jsonValue instanceof Map) {
	KeywordUtil.logInfo("Mesej berformat JSON berjaya diurai: ${firstMessage.jsonValue}")
}

KeywordUtil.markPassed("Kafka consumer berjaya menerima dan mengesahkan ${messages.size()} mesej daripada topic '${config.kafka.topic}'")
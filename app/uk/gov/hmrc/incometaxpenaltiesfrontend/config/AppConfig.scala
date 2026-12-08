/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.incometaxpenaltiesfrontend.config

import play.api.Configuration
import uk.gov.hmrc.incometaxpenaltiesfrontend.featureswitch.core.config.{EnableTimeMachineBanner, FeatureSwitching, UseStubForBackend, UseStubForMessageFrontend}
import uk.gov.hmrc.play.bootstrap.binders.RedirectUrl
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig

import java.net.URLEncoder
import java.time.LocalDate
import javax.inject.{Inject, Singleton}
import scala.util.Try


@Singleton
class AppConfig @Inject()(val config: Configuration, servicesConfig: ServicesConfig) extends FeatureSwitching {

  val appConfig: AppConfig = this

  val welshLanguageSupportEnabled: Boolean = config.getOptional[Boolean]("features.welsh-language-support").getOrElse(false)

  def getFeatureSwitchValue(feature: String): Boolean = config.get[Boolean](feature)

  def selfUrl: String = servicesConfig.baseUrl("income-tax-penalties-frontend")

  def incomeTaxSessionDataBaseUrl: String = servicesConfig.baseUrl("income-tax-session-data")

  lazy val ITSAPenaltiesHomeUrl: Boolean => String = isAgent =>
    s"/view-penalty/self-assessment${if(isAgent) "/agent" else ""}"

  lazy val surveyOrigin: String = servicesConfig.getString("exit-survey-origin")
  lazy val survey = s"""${servicesConfig.getString("feedback-frontend-host")}/feedback/$surveyOrigin"""

  lazy val alphaBannerUrl: String = servicesConfig.getString("alpha-banner-url")

  def penaltiesUrl: String =
    if (isEnabled(UseStubForBackend)) s"${servicesConfig.baseUrl("income-tax-penalties-stubs")}/income-tax-penalties-stubs"
    else s"${servicesConfig.baseUrl("penalties")}/penalties"

  def messagesFrontendBaseUrl: String =
    if (isEnabled(UseStubForMessageFrontend)) s"${servicesConfig.baseUrl("income-tax-penalties-stubs")}/income-tax-penalties-stubs"
    else servicesConfig.baseUrl("message-frontend")

  def btaBaseUrl: String = servicesConfig.baseUrl("business-tax-account")

  lazy val signInUrl: String = config.get[String]("signIn.url")
  lazy val signOutUrl: String = config.get[String]("signOut.url")

  val vatAgentClientLookupFrontendHost: String = "vat-agent-client-lookup-frontend.host"
  val vatAgentClientLookupFrontendStartUrl: String = "vat-agent-client-lookup-frontend.startUrl"
  private lazy val platformHost = servicesConfig.getString("host")

  private lazy val agentClientLookupRedirectUrl: String => String = uri => URLEncoder.encode(RedirectUrl(platformHost + uri).unsafeValue, "UTF-8")

  private lazy val agentClientLookupHost = servicesConfig.getConfString(vatAgentClientLookupFrontendHost, "")

  lazy val agentClientLookupStartUrl: String => String = (uri: String) =>
    agentClientLookupHost +
      servicesConfig.getConfString(vatAgentClientLookupFrontendStartUrl, "") +
      s"?redirectUrl=${agentClientLookupRedirectUrl(uri)}"

  lazy val incomeTaxPenaltiesAppealsBaseUrl: String = config.get[String]("urls.incomeTaxPenaltiesAppealsBaseUrl") + "/appeal-penalty/self-assessment"

  lazy val viewAndChangeBaseUrl: String = config.get[String]("urls.viewAndChangeBaseUrl")

  def checkWhatYouOweUrl(isAgent: Boolean): String = viewAndChangeBaseUrl + {
    if(isAgent) "/manage-self-assessment/financials/agents/what-you-owe"
    else "/manage-self-assessment/financials/what-you-owe"
  }

  lazy val enterClientUTRVandCUrl: String = config.get[String]("income-tax-view-change.enterClientUTR.url")

  lazy val timeMachineEnabled: Boolean =
    config.get[Boolean]("timemachine.enabled")

  lazy val timeMachineDate: String =
    config.get[String]("timemachine.date")

  def optCurrentDate: Option[LocalDate] = {
    if(timeMachineEnabled) {
      val optDateString = sys.props.get(TIME_MACHINE_NOW).getOrElse(timeMachineDate)
      Try(LocalDate.parse(optDateString, timeMachineDateFormatter)).toOption
    } else {
      None
    }
  }

  def isTimeMachineBannerEnabled: Boolean = {
    val enabled = isEnabled(EnableTimeMachineBanner)
    val date = optCurrentDate.getOrElse(LocalDate.now())
    logger.info(s"Time machine banner is ${if (enabled) "enabled" else "disabled"} - current time machine date is $date")
    enabled
  }

  lazy val agentServicesUrl: String = config.get[String]("agent-services-account-frontend.baseUrl") +"/agent-services-account/no-assignment"


  val guidanceOnLSPUrl: String = "https://www.gov.uk/guidance/penalties-for-making-tax-digital-for-income-tax#late-submission-penalties"

  val guidanceOnLPPUrl: String = "https://www.gov.uk/guidance/penalties-for-making-tax-digital-for-income-tax#late-paymentpenalties"
  
  val moreInformationLinkUrl: String = "https://www.gov.uk/guidance/penalties-for-making-tax-digital-for-income-tax#removing-penalty-points-and-penalties"

  val addedPointsGuidanceLinkUrl: String = "https://www.gov.uk/guidance/penalties-for-making-tax-digital-for-income-tax#if-you-already-have-penalty-points"

  val breathingSpaceGuidanceUrl: String = "https://www.gov.uk/options-for-dealing-with-your-debts/breathing-space"

  val hmrcInterestRatesUrl: String = "https://www.gov.uk/government/publications/rates-and-allowances-hmrc-interest-rates-for-late-and-early-payments"

  val agentGuidanceUrl: String = "https://www.gov.uk/guidance/choose-agents-for-making-tax-digital-for-income-tax"

  // Service Navigation Links
  lazy val ptaFrontendBase: String = servicesConfig.getString("urls.personalTaxAccountBaseUrl")
  lazy val btaFrontendBase: String = servicesConfig.getString("urls.businessTaxAccountBaseUrl")
  lazy val helpAndContactBase: String = servicesConfig.getString("urls.helpAndContactFrontendBaseUrl")
  lazy val trackingBase: String = servicesConfig.getString("urls.trackingFrontendBaseUrl")

  lazy val businessTaxAccountManageAccountUrl: String = s"$btaFrontendBase/manage-account"
  lazy val businessTaxAccountMessagesUrl: String = s"$btaFrontendBase/messages"
  lazy val businessTaxAccountHelpUrl: String = s"$helpAndContactBase/business-account/help"

  lazy val personalTaxAccountMessagesUrl: String = s"$ptaFrontendBase/messages"
  lazy val personalTaxAccountCheckProgressUrl: String = s"$trackingBase/track"
  lazy val personalTaxAccountProfileUrl: String = s"$ptaFrontendBase/profile-and-settings"
  lazy val personalTaxAccountBtaUrl: String = s"$btaFrontendBase"

}

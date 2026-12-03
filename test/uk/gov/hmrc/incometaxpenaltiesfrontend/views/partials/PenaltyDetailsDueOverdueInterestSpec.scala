/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.incometaxpenaltiesfrontend.views.partials

import org.jsoup.Jsoup
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Lang, Messages, MessagesApi}
import uk.gov.hmrc.incometaxpenaltiesfrontend.config.AppConfig
import uk.gov.hmrc.incometaxpenaltiesfrontend.views.html.partials.PenaltyDetailsDueOverdueInterest

import java.time.LocalDate

class PenaltyDetailsDueOverdueInterestSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private lazy val messagesApi: MessagesApi = app.injector.instanceOf[MessagesApi]
  implicit private lazy val appConfig: AppConfig = app.injector.instanceOf[AppConfig]

  "PenaltyDetailsDueOverdueInterest" should {
    "render the pay-by and interest-rate details when the penalty is not overdue" in {
      implicit val messages: Messages = messagesApi.preferred(Seq(Lang("en")))
      val payPenaltyBy = LocalDate.of(2025, 1, 15)
      val document = Jsoup.parse(PenaltyDetailsDueOverdueInterest(Some(payPenaltyBy)).toString)

      document.getElementById("penaltyDetailsExtraText").text() shouldBe
        "Pay by 15 January 2025 to stop interest from being added to your penalty."
      document.getElementById("penaltyDetailsExtraTextOverdue") shouldBe null
      document.getElementById("penaltyDetailsExtraTextOverdueInterestCharged") shouldBe null
      document.getElementById("penaltyDetailsMoreDetails").text() shouldBe
        "Find out more about HMRC interest rates (opens in new tab)."

      val interestRatesLink = document.select("#penaltyDetailsMoreDetails a")
      interestRatesLink.attr("href") shouldBe appConfig.hmrcInterestRatesUrl
      interestRatesLink.attr("target") shouldBe "_blank"
      interestRatesLink.attr("rel") shouldBe "noopener noreferrer"
    }

    "render interest details without a pay-by message when no date is provided" in {
      implicit val messages: Messages = messagesApi.preferred(Seq(Lang("en")))
      val document = Jsoup.parse(PenaltyDetailsDueOverdueInterest().toString)

      document.getElementById("penaltyDetailsExtraText") shouldBe null
      document.getElementById("penaltyDetailsMoreDetails") should not be null
    }

    Seq(false, true).foreach { isAgent =>
      s"render the overdue interest details for an agent = $isAgent" in {
        implicit val messages: Messages = messagesApi.preferred(Seq(Lang("en")))
        val document = Jsoup.parse(
          PenaltyDetailsDueOverdueInterest(isOverdue = true, isAgent = isAgent).toString
        )

        document.getElementById("penaltyDetailsExtraTextOverdue").text() shouldBe
          "This penalty is overdue. We are charging interest."
        document.getElementById("penaltyDetailsExtraText") shouldBe null
        document.getElementById("penaltyDetailsExtraTextOverdueInterestCharged").text() shouldBe
          "Interest is charged separately and is not included in the penalty amount. You’ll see any interest due when you check what you owe and pay."

        val checkWhatYouOweLink = document.select("#penaltyDetailsExtraTextOverdueInterestCharged a")
        checkWhatYouOweLink.attr("href") shouldBe appConfig.checkWhatYouOweUrl(isAgent)
        checkWhatYouOweLink.text() shouldBe "check what you owe and pay."

        val interestRatesLink = document.select("#penaltyDetailsMoreDetails a")
        interestRatesLink.attr("href") shouldBe appConfig.hmrcInterestRatesUrl
        interestRatesLink.attr("target") shouldBe "_blank"
        interestRatesLink.attr("rel") shouldBe "noopener noreferrer"
      }
    }
  }
}

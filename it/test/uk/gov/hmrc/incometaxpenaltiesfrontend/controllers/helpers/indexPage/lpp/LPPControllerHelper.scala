/*
 * Copyright 2025 HM Revenue & Customs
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

package uk.gov.hmrc.incometaxpenaltiesfrontend.controllers.helpers.indexPage.lpp

import org.jsoup.nodes.Document
import uk.gov.hmrc.incometaxpenaltiesfrontend.controllers.helpers.ControllerISpecHelper
import uk.gov.hmrc.incometaxpenaltiesfrontend.penaltyDetails.users.UserDetailsData
import uk.gov.hmrc.incometaxpenaltiesfrontend.penaltyDetails.users.lpp.*

import scala.annotation.unused

trait LPPControllerHelper extends ControllerISpecHelper {

  val lppUsers: Map[String, UserDetailsData] = Map(
    "AA100000A" -> AA100000A,
    "AA100000B" -> AA100000B,
    "AA100001B" -> AA100001B,
    "AA100001C" -> AA100001C,
    "AA100002B" -> AA100002B,
    "AA100000C" -> AA100000C,
    "AA100000D" -> AA100000D,
    "AA100001A" -> AA100001A,
    "AA100011A" -> AA100011A,
    "AA100001D" -> AA100001D,
    "AA100002C" -> AA100002C,
    "AA120000C" -> AA120000C,
    "AA120001A" -> AA120001A,
    "AA120001B" -> AA120001B,
    "AA120001C" -> AA120001C,
    "AA120001D" -> AA120001D,
    "AA123450A" -> AA123450A,
    "AA200000A" -> AA200000A,
    "AA200001A" -> AA200001A,
    "AA200002B" -> AA200002B,
    "AA200002C" -> AA200002C,
    "AA200002D" -> AA200002D,
    "AA200003A" -> AA200003A,
    "AA200000B" -> AA200000B,
    "AA200000C" -> AA200000C,
    "AA200000D" -> AA200000D,
    "AA210002C" -> AA210002C,
    "AA200001B" -> AA200001B,
    "AA200010A" -> AA200010A,
    "AA220002C" -> AA220002C,
    "AA222220A" -> AA222220A,
    "AA233330A" -> AA233330A,
    "AA233330B" -> AA233330B,
    "AA233330C" -> AA233330C,
    "AA233331B" -> AA233331B,
    "AA233333B" -> AA233333B,
    "AA233440A" -> AA233440A,
    "AA244440A" -> AA244440A,
    "AC100000A" -> AC100000A,
    "AC100000B" -> AC100000B,
    "AC100001A" -> AC100001A,
    "AC100001B" -> AC100001B,
    "AC100002A" -> AC100002A,
    "AC100002B" -> AC100002B,
    "AC200000A" -> AC200000A,
    "AC200000B" -> AC200000B,
    "AC200000C" -> AC200000C,
    "AC200000D" -> AC200000D,
    "AC210000D" -> AC210000D,
    "AL200001A" -> AL200001A,
    "AL300001A" -> AL300001A,
    "AL300002A" -> AL300002A,
    "AL300003A" -> AL300003A,
    "PE000002A" -> PE000002A,
    "AA100000B-overdue" -> AA100000BOverdue,
    "AA100001B-overdue" -> AA100001BOverdue,
    "AA100001C-overdue" -> AA100001COverdue,
    "AA100011A-overdue" -> AA100011AOverdue,
    "AA100002C-overdue" -> AA100002COverdue,
    "AA200000A-overdue" -> AA200000AOverdue,
    "AA200001A-overdue" -> AA200001AOverdue,
    "AA200000B-overdue" -> AA200000BOverdue,
    "AA200000C-overdue" -> AA200000COverdue,
    "AA200010A-overdue" -> AA200010AOverdue,
    "AA222220A-overdue" -> AA222220AOverdue,
    "AA233330A-overdue" -> AA233330AOverdue,
    "AA233330B-overdue" -> AA233330BOverdue,
    "AA233330C-overdue" -> AA233330COverdue,
    "AC100001A-overdue" -> AC100001AOverdue,
    "AC100001B-overdue" -> AC100001BOverdue,
    "AC100002A-overdue" -> AC100002AOverdue,
    "AA120001B-overdue" -> AA120001BOverdue,
    "AA120001C-overdue" -> AA120001COverdue,
    "AC100002B-overdue" -> AC100002BOverdue,
    "AL200001A-overdue" -> AL200001AOverdue,
    "AA244440A-overdue" -> AA244440AOverdue,
    "AC200000C-overdue" -> AC200000COverdue,
    "AC200000D-overdue" -> AC200000DOverdue,
  )

  def validatePenaltyOverview(document: Document, expectedContent: String, isAgent: Boolean = false): Unit = {
    if (expectedContent.equals("")) {
      document.getElementById("penaltiesOverview") shouldBe null
    } else {
      val overview = document.getElementById("penaltiesOverview")
      document.getElementById("overviewHeading").text() shouldBe "Overview"
      overview.text() shouldBe expectedContent
      document.getElementById("appealDetailsHeading").text() shouldBe "Penalty and appeal details"
      if (isAgent) {
        document.getSubmitButton.text() shouldBe "Check what your client owes"
      } else {
        document.getSubmitButton.text() shouldBe "Check what you owe"
      }
    }
  }

  def validateNoLSPPenalties(document: Document, @unused isAgent: Boolean = false): Unit = {
    val lspTabContent = getLSPTabContent(document)
    lspTabContent.getElementById("lspHeading").text() shouldBe "Late submission penalties"
    val expectedLSPContent = "You do not have any active late submission penalties."
    lspTabContent.getElementsByClass("govuk-body").first().text() shouldBe expectedLSPContent
  }

  
}

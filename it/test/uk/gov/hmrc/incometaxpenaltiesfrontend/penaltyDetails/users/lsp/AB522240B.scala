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

package uk.gov.hmrc.incometaxpenaltiesfrontend.penaltyDetails.users.lsp

import org.jsoup.nodes.Element
import uk.gov.hmrc.incometaxpenaltiesfrontend.penaltyDetails.users.UserDetailsData

// Covers the independent "informal standover" business rule: when appealStatus is not Unappealable (99)
// and lspInformalStandover is true, the penalty is shown as "Paused" and gets a
// "Status details: Collection paused" row, regardless of Breathing Space or threshold being met.
object AB522240B extends UserDetailsData {

  override val nino: String = "AB522240B"
  override val hasFinancialLSP: Boolean = false
  override val numberOfLSPPenalties: Int = 1

  override val expectedNumberOfLSPPenaltyCards: Int = 1
  override val expectedNumberOfLPPPenaltyCards: Int = 0

  def penaltyCard0ExpectedContent(card: Element): Unit = {
    validatePenaltyCardTitle(card, expectedTitle = "Penalty point 1: Late update")
    validateCardTag(card, expectedTag = "Paused")
    val cardRows = getCardsRows(card)
    cardRows.size() shouldBe 6
    validateSummary(cardRows.get(0), "Missing or late income sources", "JB Painting and Decorating UK property rental income")
    validateSummary(cardRows.get(1), "Update period", "6 July 2027 to 5 October 2027")
    validateSummary(cardRows.get(2), "Update due", "7 November 2027")
    validateSummary(cardRows.get(3), "Update submitted", "1 December 2027")
    validateSummary(cardRows.get(4), "Point due to expire", "7 December 2029")
    validateSummary(cardRows.get(5), "Status details", "Collection paused")
  }

  override val expectedPenaltyCardsContent: Map[Int, Element => Unit] = Map(
    0 -> penaltyCard0ExpectedContent
  )

  override val expectedOverviewText: String =
    "Overview Your account has 1 late submission penalty point"

  override val timeMachineDate: String = "02/12/2027"
}

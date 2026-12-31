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
// Scenario: threshold met (4 active points = regimeThreshold 4), with the triggering
// financial penalty (point 4) also under informal standover.
object AB522240B extends UserDetailsData {

  override val nino: String = "AB522240B"
  override val hasFinancialLSP: Boolean = true
  override val numberOfLSPPenalties: Int = 4

  override val expectedNumberOfLSPPenaltyCards: Int = 4
  override val expectedNumberOfLPPPenaltyCards: Int = 0

  def penaltyCard0ExpectedContent(card: Element): Unit = {
    validatePenaltyCardTitle(card, expectedTitle = "Penalty point 4: Late update - £200 penalty")
    validateCardTag(card, expectedTag = "Paused")
    val cardRows = getCardsRows(card)
    cardRows.size() shouldBe 6
    validateSummary(cardRows.get(0), "Missing or late income sources", "JB Painting and Decorating UK property rental income")
    validateSummary(cardRows.get(1), "Pay penalty by", "22 December 2027")
    validateSummary(cardRows.get(2), "Update period", "6 July 2027 to 5 October 2027")
    validateSummary(cardRows.get(3), "Update due", "7 November 2027")
    validateSummary(cardRows.get(4), "Update submitted", "Not yet received")
    validateSummary(cardRows.get(5), "Status details", "Collection paused")
  }

  def penaltyCard1ExpectedContent(card: Element): Unit = {
    validatePenaltyCardTitle(card, expectedTitle = "Penalty point 3: Late update")
    validateCardTag(card, expectedTag = "Active")
    val cardRows = getCardsRows(card)
    cardRows.size() shouldBe 4
    validateSummary(cardRows.get(0), "Missing or late income sources", "JB Painting and Decorating")
    validateSummary(cardRows.get(1), "Update period", "6 April 2027 to 5 July 2027")
    validateSummary(cardRows.get(2), "Update due", "7 August 2027")
    validateSummary(cardRows.get(3), "Update submitted", "1 September 2027")
  }

  def penaltyCard2ExpectedContent(card: Element): Unit = {
    validatePenaltyCardTitle(card, expectedTitle = "Penalty point 2: Late update")
    validateCardTag(card, expectedTag = "Active")
    val cardRows = getCardsRows(card)
    cardRows.size() shouldBe 4
    validateSummary(cardRows.get(0), "Missing or late income sources", "JB Painting and Decorating")
    validateSummary(cardRows.get(1), "Update period", "6 January 2027 to 5 April 2027")
    validateSummary(cardRows.get(2), "Update due", "7 May 2027")
    validateSummary(cardRows.get(3), "Update submitted", "Not yet received")
  }

  def penaltyCard3ExpectedContent(card: Element): Unit = {
    validatePenaltyCardTitle(card, expectedTitle = "Penalty point 1: Late update")
    validateCardTag(card, expectedTag = "Active")
    val cardRows = getCardsRows(card)
    cardRows.size() shouldBe 4
    validateSummary(cardRows.get(0), "Missing or late income sources", "JB Painting and Decorating")
    validateSummary(cardRows.get(1), "Update period", "6 October 2026 to 5 January 2027")
    validateSummary(cardRows.get(2), "Update due", "7 February 2027")
    validateSummary(cardRows.get(3), "Update submitted", "Not yet received")
  }

  override val expectedPenaltyCardsContent: Map[Int, Element => Unit] = Map(
    0 -> penaltyCard0ExpectedContent,
    1 -> penaltyCard1ExpectedContent,
    2 -> penaltyCard2ExpectedContent,
    3 -> penaltyCard3ExpectedContent
  )

  override val expectedOverviewText: String =
    "Overview Your account has: a late submission penalty the maximum number of late submission penalty points Check what you owe"

  override val timeMachineDate: String = "02/06/2027"
}

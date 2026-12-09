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

package uk.gov.hmrc.incometaxpenaltiesfrontend.views.helpers

import fixtures.LPPDetailsTestData
import fixtures.messages.LPPCardMessages
import org.scalamock.scalatest.MockFactory
import org.scalatest.TestSuite
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Lang, Messages, MessagesApi}
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.appealInfo.{AppealLevelEnum, AppealStatusEnum}
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lpp.LPPPenaltyCategoryEnum
import uk.gov.hmrc.incometaxpenaltiesfrontend.utils.{CurrencyFormatter, DateFormatter, TimeMachine}
import uk.gov.hmrc.incometaxpenaltiesfrontend.viewModels.LatePaymentPenaltySummaryCard
import uk.gov.hmrc.incometaxpenaltiesfrontend.views.helpers.mocks.MockLPPSummaryListRowHelper

import java.time.LocalDate

class LPPCardHelperSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite with DateFormatter
  with LPPDetailsTestData with MockLPPSummaryListRowHelper with TagHelper with SummaryListRowHelper with MockFactory { this: TestSuite =>

  lazy val messagesApi: MessagesApi = app.injector.instanceOf[MessagesApi]
  lazy val lppSummaryListRowHelper: LPPCardHelper = new LPPCardHelper(mockLPPSummaryListRowHelper)

  "LPPCardHelper" when {

    for (isBreathingSpace <- Seq(true, false)) {

      Seq(LPPCardMessages.English, LPPCardMessages.Welsh).foreach { messagesForLanguage =>

        implicit val msgs: Messages = messagesApi.preferred(Seq(Lang(messagesForLanguage.lang.code)))
        implicit val tm: TimeMachine = mock[TimeMachine]

        s"when language is set to '${messagesForLanguage.lang.name}' and breathingSpace = $isBreathingSpace" when {

          "calling .createLateSubmissionPenaltyCards()" when {

            "rendering a LPP1 or LPP2" when {

              "is NOT being appealed" should {

                "construct a card with correct messages and summary rows" in {

                  val penalty1 = sampleUnpaidLPP1

                  mockPayPenaltyByRow(penalty1)(None)
                  mockIncomeTaxPeriodRow(penalty1)(testTaxPeriodRow)
                  mockIncomeTaxDueRow(penalty1)(testDueDateRow)
                  mockIncomeTaxPaymentDateRow(penalty1)(testPaymentDateRow)
                  mockAppealStatusSummaryRow(penalty1.appealStatus, penalty1.appealLevel, penalty1.previousRejection)(None)
                  if(isBreathingSpace) {
                    mockBreathingSpaceStatusRow()(testBreathingSpaceRow)
                  }

                  lppSummaryListRowHelper.createLatePaymentPenaltyCards(Seq(penalty1 -> 1), isBreathingSpace) shouldBe
                    Seq(LatePaymentPenaltySummaryCard(
                      index = 1,
                      cardTitle = if(penalty1.supplement.contains(true) && penalty1.penaltyCategory == LPPPenaltyCategoryEnum.LPP2) {messagesForLanguage.cardTitleSupplementaryPenaltyLPP2(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.amountDue))} else if(penalty1.supplement.contains(true)) {messagesForLanguage.cardTitleSupplementaryPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.amountDue))} else messagesForLanguage.cardTitleFirstPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.amountDue)),
                      cardRows = Seq(
                          testTaxPeriodRow,
                          testDueDateRow,
                          testPaymentDateRow
                        ) ++ {if(isBreathingSpace) Seq(testBreathingSpaceRow) else Seq()},
                      status = getTagStatus(penalty1, isBreathingSpace),
                      penaltyChargeReference = penalty1.penaltyChargeReference,
                      principalChargeReference = penalty1.principalChargeReference,
                      isPenaltyPaid = penalty1.isPaid,
                      amountDue = penalty1.amountDue,
                      appealStatus = penalty1.appealStatus,
                      appealLevel = penalty1.appealLevel,
                      incomeTaxIsPaid = penalty1.incomeTaxIsPaid,
                      penaltyCategory = penalty1.penaltyCategory,
                      dueDate = dateToString(penalty1.principalChargeDueDate),
                      taxPeriodStartDate = penalty1.principalChargeBillingFrom.toString,
                      taxPeriodEndDate = penalty1.principalChargeBillingTo.toString,
                      incomeTaxOutstandingAmountInPence = penalty1.incomeTaxOutstandingAmountInPence,
                      isTTPActive = false,
                      isEstimate = true,
                      supplement = Some(false)
                    ))
                }

                "use the outstanding amount in the card title when the penalty is partially paid" in {

                  val penalty1 = samplePaidLPP1.copy(
                    penaltyAmountPaid = Some(500),
                    penaltyAmountOutstanding = Some(BigDecimal(501.45))
                  )

                  mockPayPenaltyByRow(penalty1)(None)
                  mockIncomeTaxPeriodRow(penalty1)(testTaxPeriodRow)
                  mockIncomeTaxDueRow(penalty1)(testDueDateRow)
                  mockIncomeTaxPaymentDateRow(penalty1)(testPaymentDateRow)
                  mockAppealStatusSummaryRow(penalty1.appealStatus, penalty1.appealLevel, penalty1.previousRejection)(None)
                  if(isBreathingSpace) {
                    mockBreathingSpaceStatusRow()(testBreathingSpaceRow)
                  } else {
                    (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2025, 1, 1)).once()
                  }

                  lppSummaryListRowHelper.createLatePaymentPenaltyCards(Seq(penalty1 -> 1), isBreathingSpace).head.cardTitle shouldBe
                    (if(penalty1.supplement.contains(true) && penalty1.penaltyCategory == LPPPenaltyCategoryEnum.LPP2) {
                      messagesForLanguage.cardTitleSupplementaryPenaltyLPP2(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(BigDecimal(501.45)))
                    } else if(penalty1.supplement.contains(true)) {
                      messagesForLanguage.cardTitleSupplementaryPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(BigDecimal(501.45)))
                    } else {
                      messagesForLanguage.cardTitleFirstPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(BigDecimal(501.45)))
                    })
                }
              }

              "is being appealed" should {

                "construct a card with correct messages and summary rows including an Appeal Status" in {

                  val penalty1 = sampleLPP1AppealUnpaid(AppealStatusEnum.Under_Appeal, AppealLevelEnum.FirstStageAppeal)

                  mockPayPenaltyByRow(penalty1)(None)
                  mockIncomeTaxPeriodRow(penalty1)(testTaxPeriodRow)
                  mockIncomeTaxDueRow(penalty1)(testDueDateRow)
                  mockIncomeTaxPaymentDateRow(penalty1)(testPaymentDateRow)
                  mockAppealStatusSummaryRow(penalty1.appealStatus, penalty1.appealLevel, penalty1.previousRejection)(Some(testAppealStatusRow))
                  if(isBreathingSpace) {
                    mockBreathingSpaceStatusRow()(testBreathingSpaceRow)
                  }
                  if (!isBreathingSpace) (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2025, 1, 1)).twice()

                  lppSummaryListRowHelper.createLatePaymentPenaltyCards(Seq(penalty1 -> 1), isBreathingSpace) shouldBe
                    Seq(LatePaymentPenaltySummaryCard(
                      index = 1,
                      cardTitle = if(penalty1.supplement.contains(true) && penalty1.penaltyCategory == LPPPenaltyCategoryEnum.LPP2) {messagesForLanguage.cardTitleSupplementaryPenaltyLPP2(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.penaltyAmountOutstanding.getOrElse(penalty1.amountDue)))} else if(penalty1.supplement.contains(true)) {messagesForLanguage.cardTitleSupplementaryPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.penaltyAmountOutstanding.getOrElse(penalty1.amountDue)))} else messagesForLanguage.cardTitleFirstPenalty(CurrencyFormatter.parseBigDecimalTo2DecimalPlaces(penalty1.penaltyAmountOutstanding.getOrElse(penalty1.amountDue))),
                      cardRows = Seq(
                        testTaxPeriodRow,
                        testDueDateRow,
                        testPaymentDateRow,
                        testAppealStatusRow) ++ {
                          if(isBreathingSpace) Seq(testBreathingSpaceRow) else Seq()
                      },
                      status = getTagStatus(penalty1, isBreathingSpace),
                      penaltyChargeReference = penalty1.penaltyChargeReference,
                      principalChargeReference = penalty1.principalChargeReference,
                      isPenaltyPaid = penalty1.isPaid,
                      amountDue = penalty1.amountDue,
                      appealStatus = penalty1.appealStatus,
                      appealLevel = penalty1.appealLevel,
                      incomeTaxIsPaid = penalty1.incomeTaxIsPaid,
                      penaltyCategory = penalty1.penaltyCategory,
                      dueDate = dateToString(penalty1.principalChargeDueDate),
                      taxPeriodStartDate = penalty1.principalChargeBillingFrom.toString,
                      taxPeriodEndDate = penalty1.principalChargeBillingTo.toString,
                      incomeTaxOutstandingAmountInPence = penalty1.incomeTaxOutstandingAmountInPence,
                      isTTPActive = false,
                      isEstimate = false,
                      supplement = Some(false)
                    ))
                }
              }
            }

            "rendering a MANUAL penalty" should {

              "construct a card with correct messages and summary rows including an Appeal Status" in {

                val penalty1 = sampleManualLPP

                mockAddedOnRow(penalty1)(Some(testAddedOnRow))

                lppSummaryListRowHelper.createLatePaymentPenaltyCards(Seq(penalty1 -> 1), isBreathingSpace) shouldBe
                  Seq(LatePaymentPenaltySummaryCard(
                    index = 1,
                    cardTitle = messagesForLanguage.cardTitlePenaltyDetailsLetter,
                    cardRows = Seq(
                      testAddedOnRow
                    ),
                    status = getTagStatus(penalty1, isBreathingSpace),
                    penaltyChargeReference = penalty1.penaltyChargeReference,
                    principalChargeReference = penalty1.principalChargeReference,
                    isPenaltyPaid = penalty1.isPaid,
                    amountDue = penalty1.amountDue,
                    appealStatus = penalty1.appealStatus,
                    appealLevel = penalty1.appealLevel,
                    incomeTaxIsPaid = penalty1.incomeTaxIsPaid,
                    penaltyCategory = penalty1.penaltyCategory,
                    dueDate = dateToString(penalty1.principalChargeDueDate),
                    taxPeriodStartDate = penalty1.principalChargeBillingFrom.toString,
                    taxPeriodEndDate = penalty1.principalChargeBillingTo.toString,
                    incomeTaxOutstandingAmountInPence = penalty1.incomeTaxOutstandingAmountInPence,
                    isTTPActive = false,
                    isEstimate = false,
                    supplement = Some(false)
                  ))
              }
            }
          }
        }
      }
    }
  }
}

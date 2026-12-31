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

import fixtures.messages.PenaltyTagStatusMessages
import fixtures.{LPPDetailsTestData, LSPDetailsTestData}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Lang, Messages, MessagesApi}
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.appealInfo.{AppealInformationType, AppealLevelEnum, AppealStatusEnum}
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lpp.LPPPenaltyStatusEnum
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lsp.LSPPenaltyStatusEnum.Inactive
import uk.gov.hmrc.incometaxpenaltiesfrontend.utils.TimeMachine

import java.time.LocalDate

class TagHelperSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite
  with LSPDetailsTestData with LPPDetailsTestData with MockFactory {

  lazy val messagesApi: MessagesApi = app.injector.instanceOf[MessagesApi]
  implicit val tm: TimeMachine = mock[TimeMachine]
  lazy val tagHelper: TagHelper = new TagHelper {}

  "TagHelper" when {

    Seq(PenaltyTagStatusMessages.English, PenaltyTagStatusMessages.Welsh).foreach { messagesForLanguage =>

      implicit val msgs: Messages = messagesApi.preferred(Seq(Lang(messagesForLanguage.lang.code)))


      s"rendering in language '${messagesForLanguage.lang.name}'" when {

        "For a Late Submission Penalty" when {

          "calling .getTagStatus()" when {

            "provided with a Penalty Point (non-Financial)" when {

              "status is 'Active'" should {

                "generate an Active tag model with correct message and class" in {

                  val tag = tagHelper.getTagStatus(sampleLateSubmissionPoint, false, 2)

                  tag.classes shouldBe ""
                  tag.content shouldBe Text(messagesForLanguage.active)
                }
              }

              "lspInformalStandover is 'true' and appeal status is not Unappealable ('99')" should {

                "generate a Paused (purple) tag model, independently of Breathing Space" in {

                  val tag = tagHelper.getTagStatus(sampleLateSubmissionPointWithInformalStandover, false, 2)

                  tag.classes shouldBe "govuk-tag--purple"
                  tag.content shouldBe Text(messagesForLanguage.breathingSpace)
                }

                "generate a Paused (purple) tag model even when Breathing Space is also active" in {

                  val tag = tagHelper.getTagStatus(sampleLateSubmissionPointWithInformalStandover, true, 2)

                  tag.classes shouldBe "govuk-tag--purple"
                  tag.content shouldBe Text(messagesForLanguage.breathingSpace)
                }
              }

              "lspInformalStandover is 'true' but the appeal status is Unappealable ('99')" should {

                "NOT generate a Paused (purple) tag model" in {

                  val tag = tagHelper.getTagStatus(sampleLateSubmissionPointWithInformalStandover.copy(
                    appealInformation = Some(Seq(
                      AppealInformationType(
                        appealStatus = Some(AppealStatusEnum.Unappealable),
                        appealLevel = Some(AppealLevelEnum.FirstStageAppeal)
                      )
                    ))
                  ), false, 2)

                  tag.classes should not be "govuk-tag--purple"
                  tag.content shouldBe Text(messagesForLanguage.active)
                }
              }

              "lspInformalStandover is 'false'" should {

                "NOT generate a Paused (purple) tag model" in {

                  val tag = tagHelper.getTagStatus(sampleLateSubmissionPoint.copy(lspInformalStandover = Some(false)), false, 2)

                  tag.classes should not be "govuk-tag--purple"
                  tag.content shouldBe Text(messagesForLanguage.active)
                }
              }

              "status is 'Inactive'" when {

                "the appeal status is 'Upheld'" should {

                  "generate an Cancelled tag model with correct message and class" in {

                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPoint.copy(
                      penaltyStatus = Inactive,
                      appealInformation = Some(Seq(
                        AppealInformationType(
                          appealStatus = Some(AppealStatusEnum.Upheld),
                          appealLevel = Some(AppealLevelEnum.FirstStageAppeal)
                        )
                      ))
                    ),
                      false,
                      2
                    )

                    tag.classes shouldBe "govuk-tag--grey"
                    tag.content shouldBe Text(messagesForLanguage.cancelled)
                  }
                }

                "the appeal status is not 'Upheld'" when {

                  "period of compliance has not been achieved" should {

                    "generate an Inactive tag model with correct message and class" in {

                      val tag = tagHelper.getTagStatus(sampleLateSubmissionPoint.copy(penaltyStatus = Inactive), false, 2)

                      tag.classes shouldBe ""
                      tag.content shouldBe Text(messagesForLanguage.expired)
                    }
                  }

                  "period of compliance has been achieved" should {

                    "generate an Inactive tag model with correct message and class" in {

                      val tag = tagHelper.getTagStatus(sampleLateSubmissionPoint.copy(penaltyStatus = Inactive), false, 2, pointsRemovedAfterPoc = Some(true))

                      tag.classes shouldBe ""
                      tag.content shouldBe Text(messagesForLanguage.removed)
                    }
                  }
                }
              }
            }

            "provided with a Financial Penalty" when {

              "status is 'Active'" when {

                "their is no outstanding amount" should {

                  "generate a Paid tag model with correct message and class" in {

                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge.copy(
                      chargeOutstandingAmount = Some(BigDecimal(0))
                    ), false, 2)

                    tag.classes shouldBe "govuk-tag--green"
                    tag.content shouldBe Text(messagesForLanguage.paid)
                  }
                }

                "their is an outstanding amount, that is not paid at all" should {

                  "generate a Due tag model with correct message and class with outstanding amount" in {
                    (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2021, 3, 7))
                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge, false, 2)

                    tag.classes shouldBe "govuk-tag--yellow"
                    tag.content shouldBe Text(messagesForLanguage.due)
                  }

                  "generate an Overdue tag model with correct message and class with outstanding amount which is not paid in time" in {
                    (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2025, 8, 11))

                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge, false, 2)

                    tag.classes shouldBe "govuk-tag--red"
                    tag.content shouldBe Text(messagesForLanguage.overdue)
                  }
                }

                "their is an outstanding amount, that is partially paid" should {

                  "generate a Partially Paid tag model with correct message and class with outstanding amount" in {
                    (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2021, 3, 7)).atLeastOnce()
                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge.copy(
                      chargeAmount = Some(BigDecimal(100)),
                      chargeOutstandingAmount = Some(BigDecimal(25.69))
                    ), false, 2)

                    tag.classes shouldBe "govuk-tag--yellow"
                    tag.content shouldBe Text(messagesForLanguage.due)
                  }

                  "when left to pay amount has .00 as decimals, then don't show pence" in {
                    (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2021, 3, 7)).atLeastOnce()
                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge.copy(
                      chargeAmount = Some(BigDecimal(100)),
                      chargeOutstandingAmount = Some(BigDecimal(25))
                    ), false, 2)

                    tag.classes shouldBe "govuk-tag--yellow"
                    tag.content shouldBe Text(messagesForLanguage.due)
                  }
                }
              }

              "status is 'Inactive'" when {

                "the appeal status is 'Upheld'" should {

                  "generate an Cancelled tag model with correct message and class" in {

                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge.copy(
                      penaltyStatus = Inactive,
                      appealInformation = Some(Seq(
                        AppealInformationType(
                          appealStatus = Some(AppealStatusEnum.Upheld),
                          appealLevel = Some(AppealLevelEnum.FirstStageAppeal)
                        )
                      ))
                    ), false, 2)

                    tag.classes shouldBe "govuk-tag--grey"
                    tag.content shouldBe Text(messagesForLanguage.cancelled)
                  }
                }

                "the appeal status is not 'Upheld'" should {

                  "generate an Inactive tag model with correct message and class" in {

                    val tag = tagHelper.getTagStatus(sampleLateSubmissionPenaltyCharge.copy(penaltyStatus = Inactive), false, 2)

                    tag.classes shouldBe ""
                    tag.content shouldBe Text(messagesForLanguage.expired)
                  }
                }
              }
            }
          }
        }

        "For a Late Payment Penalty" when {

          "calling .getTagStatus()" when {

            "the penalty has been appealed and upheld" should {

              "generate a Cancelled tag model with correct message and class" in {

                val tag = tagHelper.getTagStatus(sampleLPP1AppealPaid(AppealStatusEnum.Upheld, AppealLevelEnum.FirstStageAppeal), false)

                tag.classes shouldBe "govuk-tag--grey"
                tag.content shouldBe Text(messagesForLanguage.cancelled)
              }
            }

            "the penalty has NOT been paid (accruing interest)" should {

              "generate an Estimate tag model with correct message and class" in {

                val tag = tagHelper.getTagStatus(sampleUnpaidLPP1, false)

                tag.classes shouldBe ""
                tag.content shouldBe Text(messagesForLanguage.estimate)
              }
            }

            "the penalty has NOT been paid (NOT accruing interest)" should {

              "generate an Estimate tag model with correct message and class" in {
                (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2021, 3, 7))
                val tag = tagHelper.getTagStatus(sampleUnpaidLPP1.copy(
                  penaltyStatus = LPPPenaltyStatusEnum.Posted),
                  false
                )

                tag.classes shouldBe "govuk-tag--yellow"
                tag.content shouldBe Text(messagesForLanguage.due)
              }
            }

            "the penalty has been fully paid" should {

              "generate a Paid tag model with correct message and class" in {

                val tag = tagHelper.getTagStatus(samplePaidLPP1, false)

                tag.classes shouldBe "govuk-tag--green"
                tag.content shouldBe Text(messagesForLanguage.paid)
              }
            }

            "the penalty has been partially paid" should {

              "generate a Paid tag model with correct message and class" in {
                (() => tm.getCurrentDate()).expects().returning(LocalDate.of(2021, 3, 7)).atLeastOnce()
                val tag = tagHelper.getTagStatus(samplePaidLPP1.copy(
                  penaltyAmountPaid = Some(500),
                  penaltyAmountOutstanding = Some(501.45)
                ),
                  false
                )

                tag.classes shouldBe "govuk-tag--yellow"
                tag.content shouldBe Text(messagesForLanguage.due)
              }
            }
          }
        }
      }
    }

    "calling .isLspInformalStandover()" should {

      "return true" when {

        "lspInformalStandover is 'true' and the appeal status is not Unappealable ('99')" in {

          tagHelper.isLspInformalStandover(sampleLateSubmissionPointWithInformalStandover) shouldBe true
        }

        "lspInformalStandover is 'true' and there is no appeal status" in {

          tagHelper.isLspInformalStandover(sampleLateSubmissionPoint.copy(
            lspInformalStandover = Some(true),
            appealInformation = None
          )) shouldBe true
        }
      }

      "return false" when {

        "lspInformalStandover is 'false'" in {

          tagHelper.isLspInformalStandover(sampleLateSubmissionPoint.copy(
            lspInformalStandover = Some(false)
          )) shouldBe false
        }

        "lspInformalStandover is not defined" in {

          tagHelper.isLspInformalStandover(sampleLateSubmissionPoint.copy(
            lspInformalStandover = None
          )) shouldBe false
        }

        "lspInformalStandover is 'true' but the appeal status is Unappealable ('99')" in {

          tagHelper.isLspInformalStandover(sampleLateSubmissionPointWithInformalStandover.copy(
            appealInformation = Some(Seq(
              AppealInformationType(
                appealStatus = Some(AppealStatusEnum.Unappealable),
                appealLevel = Some(AppealLevelEnum.FirstStageAppeal)
              )
            ))
          )) shouldBe false
        }
      }
    }
  }
}

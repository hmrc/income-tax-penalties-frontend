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

import play.api.i18n.Messages
import play.twirl.api.Html
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import uk.gov.hmrc.govukfrontend.views.viewmodels.tag.Tag
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.appealInfo.AppealStatusEnum
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lsp.{LSPDetails, LSPPenaltyStatusEnum, LSPTypeEnum}
import uk.gov.hmrc.incometaxpenaltiesfrontend.utils._
import uk.gov.hmrc.incometaxpenaltiesfrontend.viewModels.LateSubmissionPenaltySummaryCard

import java.time.{LocalDate, MonthDay}
import javax.inject.Inject

class LSPCardHelper @Inject()(summaryRow: LSPSummaryListRowHelper)(implicit timeMachine: TimeMachine) extends SummaryListRowHelper with TagHelper with DateFormatter {

  def createLateSubmissionPenaltyCards(penalties: Seq[LSPDetails],
                                       threshold: Int,
                                       activePoints: Int,
                                       isBreathingSpace: Boolean,
                                       pointsRemovedAfterPeriodOfCompliance: Boolean = false,
                                       )
                                      (implicit messages: Messages): Seq[LateSubmissionPenaltySummaryCard] = {

    val activePenalties: Seq[(LSPDetails, Int)] =
      penalties.filter(_.penaltyStatus != LSPPenaltyStatusEnum.Inactive).reverse.zipWithIndex

    penalties.map { penalty =>
      val penaltyWithPoints = findAndReindexPointIfIsActive(activePenalties, penalty)
      val reason = s": ${penaltyReason(penaltyWithPoints.dueDate)}"
      penaltyWithPoints.lspTypeEnum match {
        case LSPTypeEnum.AddedFAP =>
          addedPointCard(penaltyWithPoints, activePoints >= threshold, reason, isBreathingSpace, threshold)
        case LSPTypeEnum.RemovedFAP | LSPTypeEnum.RemovedPoint =>
          removedPointCard(penaltyWithPoints, pointsRemovedAfterPeriodOfCompliance, isBreathingSpace, threshold)
        case LSPTypeEnum.AppealedPoint | LSPTypeEnum.Point =>
          pointSummaryCard(penaltyWithPoints, threshold, activePoints >= threshold, reason, isBreathingSpace)
        case _ =>
          financialSummaryCard(penaltyWithPoints, threshold, reason, isBreathingSpace)
      }
    }
  }

  private def penaltyReason(dueDate: Option[LocalDate])(implicit messages: Messages): String = {
    if (dueDate.exists(d => MonthDay.from(d) == MonthDay.of(1, 31)))
      messages("lsp.cardTitle.lateTaxReturn")
    else
      messages("lsp.cardTitle.lateUpdate")
  }

  private def addedPointCard(p: LSPDetails, thresholdMet: Boolean, reason: String, isBreathingSpace: Boolean, threshold: Int)
                            (implicit messages: Messages): LateSubmissionPenaltySummaryCard = {

    val order = p.penaltyOrder.getOrElse("")

    val cardTitle =
      if (thresholdMet) {
        messages("lsp.cardTitle.addedPoint", order)
      } else {
        messages("lsp.cardTitle.addedPoint", order, reason)
      }
    val rows = Seq(
      summaryListRow(
        label = messages("lsp.addedOn.key"),
        value = Html(dateToString(p.penaltyCreationDate))
      )
    ) ++
      (if (!thresholdMet) Seq(summaryRow.pointExpiryDate(p)) else Nil) ++
      (if (isLspInformalStandover(p)) Seq(summaryRow.informalStandoverStatusRow()) else Nil)

    buildLSPSummaryCard(
      cardTitle            = cardTitle,
      rows                 = rows,
      penalty              = p,
      isBreathingSpace     = isBreathingSpace,
      threshold            = threshold,
      isAnAddedPoint       = true,
      isAnAddedOrRemovedPoint = true
    )
  }


  def financialSummaryCard(penalty: LSPDetails, threshold: Int, reason: String, isBreathingSpace: Boolean)(implicit messages: Messages): LateSubmissionPenaltySummaryCard = {

    val currencyFormat = CurrencyFormatter.parseBigDecimalNoPaddedZeroToFriendlyValue(penalty.originalAmount)
    val penaltyOrder     = penalty.penaltyOrder.getOrElse("")

    val cardTitle =
      if(penalty.penaltyOrder.exists(_.toInt >= threshold)) {
        if (penalty.penaltyStatus == LSPPenaltyStatusEnum.Inactive) {
          if(penalty.appealStatus.contains(AppealStatusEnum.Upheld)) {
            messages("lsp.cardTitle.removedPoint")
          } else {
              messages("lsp.cardTitle.additionalFinancialPoint.successful", currencyFormat)
          }
        } else {
          if (penalty.penaltyOrder.exists(_.toInt == threshold)){
            messages(s"lsp.cardTitle.financialPoint",penaltyOrder, reason, currencyFormat)
          } else {
            messages("lsp.cardTitle.additionalFinancialPoint", currencyFormat, reason)
          }
        }
      } else {
        messages(s"lsp.cardTitle.point.financialNoThreshold",penaltyOrder, reason)
      }

    buildLSPSummaryCard(
      cardTitle,
      rows = Seq(
        summaryRow.missingOrLateIncomeSourcesSummaryRow(penalty),
        summaryRow.payPenaltyByRow(penalty, threshold),
        summaryRow.taxPeriodSummaryRow(penalty),
        summaryRow.taxYearSummaryRow(penalty),
        summaryRow.dueDateSummaryRow(penalty),
        Some(summaryRow.receivedDateSummaryRow(penalty)),
        summaryRow.appealStatusRow(penalty.appealStatus, penalty.appealLevel, penalty.previousRejection)
      ).flatten ++
        (if (isBreathingSpace) Some(summaryRow.breathingSpaceStatusRow()) else None) ++
        (if (isLspInformalStandover(penalty)) Some(summaryRow.informalStandoverStatusRow()) else None),
      penalty = penalty,
      isBreathingSpace = isBreathingSpace,
      threshold = threshold
    )
  }

  def pointSummaryCard(penalty: LSPDetails, threshold: Int, thresholdMet: Boolean, reason: String, isBreathingSpace: Boolean)(implicit messages: Messages): LateSubmissionPenaltySummaryCard = {
    val expiredPointStatusTags: Set[Tag] = Set(
      Tag(Text(messages("status.expired"))),
      Tag(Text(messages("status.removed"))),
      Tag(Text(messages("status.cancelled")), "govuk-tag--grey"),
    )

    val currencyFormat = CurrencyFormatter.parseBigDecimalNoPaddedZeroToFriendlyValue(penalty.originalAmount)
    val pointStatusExpired = expiredPointStatusTags.contains(getTagStatus(penalty, isBreathingSpace, threshold))
    val thresholdMetPenalty = thresholdMet && penalty.originalAmount > 0

    val cardTitle =
      if(pointStatusExpired){
        messages("lsp.cardTitle.expiredPoint")
      } else {
        if(thresholdMetPenalty){
          messages("lsp.cardTitle.point.thresholdMet", penalty.penaltyOrder.getOrElse(""), reason, currencyFormat)
        }
        else {
          messages("lsp.cardTitle.point", penalty.penaltyOrder.getOrElse(""), reason)
        }
      }
    buildLSPSummaryCard(
      cardTitle = cardTitle,
      rows = Seq(
        Option.when(thresholdMetPenalty){summaryRow.payPenaltyByRow(penalty, threshold)}.flatten,
        summaryRow.missingOrLateIncomeSourcesSummaryRow(penalty),
        summaryRow.taxPeriodSummaryRow(penalty),
        summaryRow.taxYearSummaryRow(penalty),
        summaryRow.dueDateSummaryRow(penalty),
        Some(summaryRow.receivedDateSummaryRow(penalty)),
        if(getTagStatus(penalty, isBreathingSpace, threshold).content == Text(messages("status.expired"))) summaryRow.pointExpiredOnRow(penalty)
        else Option.when(!thresholdMet && !penalty.appealStatus.contains(AppealStatusEnum.Upheld)) {
          summaryRow.pointExpiryDate(penalty)
        },
          summaryRow.appealStatusRow(penalty.appealStatus, penalty.appealLevel, penalty.previousRejection),
        Option.when(isLspInformalStandover(penalty)) { summaryRow.informalStandoverStatusRow() }
      ).flatten,
      penalty = penalty,
      isBreathingSpace = isBreathingSpace,
      threshold = threshold
    )
  }

  def removedPointCard(penalty: LSPDetails, pointsRemovedAfterPeriodOfCompliance: Boolean, isBreathingSpace: Boolean, threshold: Int)(implicit messages: Messages): LateSubmissionPenaltySummaryCard = {
    val pointExpiredAndAppealRow = if(penalty.lspTypeEnum == LSPTypeEnum.RemovedPoint && !pointsRemovedAfterPeriodOfCompliance) {
      Seq(summaryRow.pointExpiredOnRow(penalty),
        summaryRow.appealStatusRow(penalty.appealStatus, penalty.appealLevel, penalty.previousRejection)
      ).flatten
    } else {
      Seq.empty
    }
    buildLSPSummaryCard(
      cardTitle = messages("lsp.cardTitle.removedPoint"),
      rows = Seq(
        summaryRow.missingOrLateIncomeSourcesSummaryRow(penalty),
        summaryRow.taxPeriodSummaryRow(penalty),
        summaryRow.taxYearSummaryRow(penalty),
        summaryRow.dueDateSummaryRow(penalty),
        Some(summaryRow.receivedDateSummaryRow(penalty))
      ).flatten ++ pointExpiredAndAppealRow,
      penalty = penalty,
      isBreathingSpace = isBreathingSpace,
      threshold = threshold,
      isAnAddedOrRemovedPoint = true,
      isManuallyRemovedPoint = !penalty.isFAP,
      pointsRemovedAfterPoc = Some(pointsRemovedAfterPeriodOfCompliance)
    )
  }

  private def buildLSPSummaryCard(cardTitle: String,
                                  rows: Seq[SummaryListRow],
                                  penalty: LSPDetails,
                                  isBreathingSpace: Boolean,
                                  threshold: Int,
                                  isAnAddedPoint: Boolean = false,
                                  isAnAddedOrRemovedPoint: Boolean = false,
                                  isManuallyRemovedPoint: Boolean = false,
                                  pointsRemovedAfterPoc: Option[Boolean] = None
                                 )(implicit messages: Messages): LateSubmissionPenaltySummaryCard = {

    LateSubmissionPenaltySummaryCard(
      cardRows = rows,
      cardTitle = cardTitle,
      status = getTagStatus(penalty, isBreathingSpace, threshold, pointsRemovedAfterPoc),
      penaltyPoint = penalty.penaltyOrder.getOrElse(""),
      penaltyId = penalty.penaltyNumber,
      isReturnSubmitted = penalty.isReturnSubmitted,
      isAddedPoint = isAnAddedPoint,
      isAppealedPoint = penalty.appealStatus.getOrElse(AppealStatusEnum.Unappealable) != AppealStatusEnum.Unappealable,
      appealStatus = penalty.appealStatus,
      appealLevel = penalty.appealLevel,
      isAddedOrRemovedPoint = isAnAddedOrRemovedPoint,
      isManuallyRemovedPoint = isManuallyRemovedPoint,
      dueDate = penalty.dueDate.map(dateToString(_)),
      penaltyCategory = penalty.penaltyCategory
    )
  }

  private def findAndReindexPointIfIsActive(indexedActivePoints: Seq[(LSPDetails, Int)], penaltyPoint: LSPDetails): LSPDetails = {
    if (indexedActivePoints.map(_._1).contains(penaltyPoint)) {
      val numberOfPoint = indexedActivePoints.find(_._1 == penaltyPoint).get._2 + 1
      penaltyPoint.copy(penaltyOrder = Some(s"$numberOfPoint"))
    } else {
      penaltyPoint
    }
  }
}

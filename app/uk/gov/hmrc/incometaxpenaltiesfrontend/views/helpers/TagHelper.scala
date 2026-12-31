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
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.tag.Tag
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.appealInfo.AppealStatusEnum
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lpp.{LPPDetails, LPPPenaltyStatusEnum}
import uk.gov.hmrc.incometaxpenaltiesfrontend.models.penaltyDetails.lsp.{LSPDetails, LSPPenaltyStatusEnum}
import uk.gov.hmrc.incometaxpenaltiesfrontend.utils.TimeMachine

import java.time.LocalDate

trait TagHelper {

  def getTagStatus(penalty: LSPDetails, isBreathingSpace: Boolean, threshold: Int, pointsRemovedAfterPoc: Option[Boolean] = None)(implicit messages: Messages, timeMachine: TimeMachine): Tag =
    penalty.penaltyStatus match {
      case LSPPenaltyStatusEnum.Inactive =>
        val isAppealStatusUpheld: Boolean = penalty.appealStatus.contains(AppealStatusEnum.Upheld)
        val isRemovedAfterPoc: Boolean = pointsRemovedAfterPoc.contains(true)
        (isAppealStatusUpheld, isRemovedAfterPoc) match {
          case (true, _) => Tag(Text(messages("status.cancelled")), "govuk-tag--grey")
          case (_, true) => Tag(Text(messages("status.removed")))
          case _ => Tag(Text(messages("status.expired")))
        }
      case _ if isBreathingSpace && isLsp4OrAdditional(penalty, threshold) => Tag(Text(messages("status.breathing.space")), "govuk-tag--purple")
      case _ if isLspInformalStandover(penalty) => Tag(Text(messages("lsp.informalStandover.tag.paused")), "govuk-tag--purple")
      case LSPPenaltyStatusEnum.Active if penalty.originalAmount > BigDecimal(0) =>
        showPaidDueOverdueTag(penalty.outstandingAmount, penalty.chargeDueDate)
      case _ =>
        Tag(Text(messages("status.active")))
    }

  def isLspInformalStandover(penalty: LSPDetails): Boolean =
    !penalty.appealStatus.contains(AppealStatusEnum.Unappealable) && penalty.lspInformalStandover.contains(true)

  def isLsp4OrAdditional(penalty: LSPDetails, threshold: Int): Boolean = {
    val isLps4AndMore = penalty.penaltyOrder.forall(_.toInt >= threshold)
    isLps4AndMore && (penalty.penaltyStatus != LSPPenaltyStatusEnum.Inactive)
  }

  def getTagStatus(penalty: LPPDetails, isBreathingSpace: Boolean)(implicit messages: Messages, timeMachine: TimeMachine): Tag =
    (penalty.appealStatus, penalty.penaltyStatus) match {
      case (Some(AppealStatusEnum.Upheld), _) => Tag(Text(messages("status.cancelled")), "govuk-tag--grey")
      case _ if isBreathingSpace => Tag(Text(messages("status.breathing.space")), "govuk-tag--purple")
      case (_, LPPPenaltyStatusEnum.Accruing) => Tag(Text(messages("status.estimate")))
      case (_, LPPPenaltyStatusEnum.Posted) if penalty.isPaid => Tag(Text(messages("status.paid")), "govuk-tag--green")
      case (_, _) => showPaidDueOverdueTag(penalty.penaltyAmountOutstanding.getOrElse(0), penalty.penaltyChargeDueDate)
    }

  private def showPaidDueOverdueTag(penaltyAmountOutstanding: BigDecimal, chargeDueDate: Option[LocalDate])(implicit messages: Messages, timeMachine: TimeMachine): Tag =
    (penaltyAmountOutstanding, chargeDueDate) match {
      case (outstanding, _) if outstanding == 0 =>
        Tag(Text(messages("status.paid")), "govuk-tag--green")
      case (outstanding, dueDate) if outstanding != 0 && dueDate.exists(payBy => timeMachine.getCurrentDate().isAfter(payBy)) =>
        Tag(Text(messages("status.overdue")), "govuk-tag--red")
      case _ =>
        Tag(Text(messages("status.due")), "govuk-tag--yellow")
    }
}

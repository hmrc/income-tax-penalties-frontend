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

package uk.gov.hmrc.incometaxpenaltiesfrontend.controllers

import org.scalatest.BeforeAndAfterEach
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.mvc.MessagesControllerComponents
import play.api.test.Helpers.stubMessagesControllerComponents
import uk.gov.hmrc.incometaxpenaltiesfrontend.config.AppConfig
import uk.gov.hmrc.incometaxpenaltiesfrontend.views.html.UnauthorisedError
import org.mockito.Mockito.{reset, times, verify, when}
import play.twirl.api.Html
import org.mockito.ArgumentMatchers.{any, eq as meq}
import play.api.test.FakeRequest
import play.api.test.Helpers.*

class UnauthorisedErrorControllerSpec extends AnyWordSpec with Matchers with MockitoSugar with BeforeAndAfterEach with GuiceOneAppPerSuite {
  lazy val appConfig: AppConfig = app.injector.instanceOf[AppConfig]
  val mockView: UnauthorisedError = mock[UnauthorisedError]
  val cc: MessagesControllerComponents = stubMessagesControllerComponents()

  def controller: UnauthorisedErrorController = new UnauthorisedErrorController(mockView, cc)(using appConfig)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockView)
    when(mockView.apply(any())(using any(), any(), any()))
      .thenReturn(Html("unauthorised-error"))
  }

  "UnauthorisedErrorController" should {
    "return 200 OK with an HTML body for an individual" in {
      val result = controller.onPageLoad(isAgent = false)(FakeRequest())
      status(result) `shouldBe` OK
      contentType(result) `shouldBe` Some("text/html")
      contentAsString(result) `shouldBe` "unauthorised-error"
    }
    "render the view when isAgent is false for an individual" in {
      val result = controller.onPageLoad(isAgent = false)(FakeRequest())
      status(result) `shouldBe` OK
      verify(mockView, times(1)).apply(meq(false))(using any(), any(), any())
    }
    "render the view when isAgent is true for an agent" in {
      val result = controller.onPageLoad(isAgent = true)(FakeRequest())
      status(result) `shouldBe` OK
      verify(mockView, times(1)).apply(meq(true))(using any(), any(), any())
    }
    "be reachable without authentication" in {
      val result = controller.onPageLoad(isAgent = false)(FakeRequest())
      status(result) `shouldBe` OK
      redirectLocation(result) `shouldBe` None
    }

  }

}

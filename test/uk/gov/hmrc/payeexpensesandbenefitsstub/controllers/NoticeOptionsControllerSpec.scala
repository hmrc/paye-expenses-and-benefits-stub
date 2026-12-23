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

package uk.gov.hmrc.payeexpensesandbenefitsstub.controllers

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.Json
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.payeexpensesandbenefitsstub.models.requests.SetNoticeOptionsRequest

class NoticeOptionsControllerSpec extends AnyWordSpec with Matchers {

  private val errorSimulationAgentReference = "AB9998"

  private def validRequest(irAgentId: String) =
    SetNoticeOptionsRequest(
      credentialId = "credential-123",
      irAgentId = irAgentId,
      setSubServices = "P6|P9|P9B",
      unsetSubServices = "SL12"
    )

  private val controller = new NoticeOptionsController(stubControllerComponents())

  "setNoticeOptions" should {

    "return 200 when the request is valid and the agent reference is not configured for error simulation" in {
      val result = controller.setNoticeOptions.apply(FakeRequest(POST, "/set-notice-options")
          .withBody(Json.toJson(validRequest("AB1234")))
      )

      status(result) mustBe OK
    }

    "return 500 when the agent reference is configured for error simulation" in {
      val result = controller.setNoticeOptions.apply(FakeRequest(POST, "/set-notice-options")
          .withBody(Json.toJson(validRequest(errorSimulationAgentReference)))
      )

      status(result) mustBe INTERNAL_SERVER_ERROR
    }
  }
}
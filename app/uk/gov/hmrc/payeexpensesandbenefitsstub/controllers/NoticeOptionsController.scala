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

import play.api.Configuration
import play.api.libs.json.{JsValue, Json, Reads}
import play.api.mvc.{Action, ControllerComponents, Request, Result}
import uk.gov.hmrc.payeexpensesandbenefitsstub.models.requests.SetNoticeOptionsRequest
import uk.gov.hmrc.payeexpensesandbenefitsstub.util.StubResource
import uk.gov.hmrc.play.bootstrap.backend.controller.BackendController

import javax.inject.{Inject, Singleton}
import scala.concurrent.Future

@Singleton()
class NoticeOptionsController @Inject()(
                                         cc: ControllerComponents,
                                       ) extends BackendController(cc) with StubResource {

  private val errorTestAgentReference = "AB9998"

  def setNoticeOptions: Action[JsValue] = Action.async(parse.json) { implicit request =>
    withBody[SetNoticeOptionsRequest]("setNoticeOptions") { payload =>

      logger.info(s"[NoticeOptionsController][setNoticeOptions] Received notice options for agent ${payload.irAgentId}")

      if (payload.irAgentId == errorTestAgentReference) {
        logger.warn(s"[NoticeOptionsController][setNoticeOptions] Simulating error for agent ${payload.irAgentId}")
        Future.successful(InternalServerError("Simulated downstream error"))
      } else {
        Future.successful(Ok)
      }
    }
  }

  private def withBody[B: Reads](method: String)
                                (f: B => Future[Result])
                                (implicit request: Request[JsValue]): Future[Result] =
    request.body.validate[B].fold(
      invalid => {
        logger.error(s"[NoticeOptionsController][$method] Failed to validate payload, errors: $invalid")
        Future.successful(BadRequest(Json.obj("message" -> s"Invalid payload: $invalid")))
      },
      f
    )
}
/*
 * Copyright (C) 2026 DENTSU SOKEN INC. All Rights Reserved.
 *
 * Unless you have purchased a commercial license,
 * the following license terms apply:
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.iplass.mtp.impl.webapi.rest;

import java.io.IOException;

import org.iplass.mtp.impl.webapi.MetaWebApi.WebApiRuntime;
import org.iplass.mtp.impl.webapi.WebApiService;
import org.iplass.mtp.spi.ServiceRegistry;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;

/**
 * コンテナレスポンスフィルター
 * <p>
 * 本クラスでは、WebApiレスポンスに対してセキュリティヘッダーを設定します。<br>
 * 設定する範囲は無条件で、
 * </p>
 */
public class MtpContainerResponseFilter implements ContainerResponseFilter {
	/** HttpServletRequest */
	@Context
	private HttpServletRequest request;

	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
			throws IOException {

		// 例外が発生している場合や、存在しないパスを設定した場合は、runtime が null となるケースがある
		var runtime = (WebApiRuntime) request.getAttribute(RestRequestContext.WEB_API_RUNTIME_NAME);
		setSecurityHeader(runtime, responseContext);
	}

	private void setSecurityHeader(WebApiRuntime runtime, ContainerResponseContext responseContext) {
		var webApiService = ServiceRegistry.getRegistry()
				.getService(WebApiService.class);

		var headers = responseContext.getHeaders();

		var ignoreDefaultCSP = runtime != null && runtime.getMetaData()
				.isUseCustomContentSecurityPolicy();

		Object contentTypeHeader = headers.getFirst(HttpHeaders.CONTENT_TYPE);
		String contentTypeString = contentTypeHeader instanceof String ? (String) contentTypeHeader
				: contentTypeHeader instanceof MediaType ? contentTypeHeader.toString()
						: contentTypeHeader != null ? contentTypeHeader.toString() : null;

		webApiService.setSecurityHeader(contentTypeString, ignoreDefaultCSP, headers::putSingle);

	}
}

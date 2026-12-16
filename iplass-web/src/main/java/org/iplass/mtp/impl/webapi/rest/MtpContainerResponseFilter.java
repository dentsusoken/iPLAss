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
import java.util.function.Consumer;

import org.iplass.mtp.impl.webapi.MetaWebApi.WebApiRuntime;
import org.iplass.mtp.impl.webapi.WebApiService;
import org.iplass.mtp.spi.ServiceRegistry;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MultivaluedMap;

/**
 * コンテナレスポンスフィルター
 * <p>
 * 本クラスでは、WebApiレスポンスに対してセキュリティヘッダーを設定します。<br>
 * Service-Configで設定された状態によって、WebApiレスポンスに対して設定されます。<br>
 * 例外やプリフライトリクエストに対しても設定されます。<br>
 * </p>
 */
public class MtpContainerResponseFilter implements ContainerResponseFilter {
	private final WebApiService webApiService = ServiceRegistry.getRegistry()
			.getService(WebApiService.class);

	/**
	 * セキュリティヘッダーの設定先となるServletレスポンス
	 * <p>
	 * コマンドやServletフィルターはHttpServletResponseにヘッダーを設定するため、こちらに追加する。<br>
	 * JAX-RSのレスポンスヘッダーに追加すると、Jerseyの書き出し時に同名のServletヘッダーが置き換えられる。<br>
	 * </p>
	 */
	@Context
	private HttpServletResponse response;

	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
			throws IOException {
		// 例外が発生している場合や、存在しないパスを設定した場合は、WebApiRuntime が null となるケースがある
		var skipDefaultCsp = requestContext.getProperty(RestRequestContext.WEB_API_RUNTIME_NAME) instanceof WebApiRuntime runtime
				&& runtime.getMetaData()
						.isUseCustomContentSecurityPolicy();

		var jaxRsHeaders = responseContext.getHeaders();
		webApiService.setSecurityHeaders(responseContext.getHeaderString(HttpHeaders.CONTENT_TYPE), skipDefaultCsp,
				(key, value) -> {
					// setHeaderで設定するヘッダーは、JAX-RSの既存値を無視してServletヘッダーを上書きする。
					removeJaxRsHeader(jaxRsHeaders, key, jaxRsHeaderKey -> {
					});
					response.setHeader(key, value);
				},
				(key, value) -> {
					// JAX-RSヘッダーに既存値がある場合はServletヘッダーへ移行し、本メソッドが設定する値を最後に追加する。
					removeJaxRsHeader(jaxRsHeaders, key, jaxRsHeaderKey -> {
						jaxRsHeaders.get(jaxRsHeaderKey)
								.forEach(jaxRsHeaderValue -> {
									if (jaxRsHeaderValue instanceof String stringValue) {
										response.addHeader(jaxRsHeaderKey, stringValue);
									} else {
										response.addHeader(jaxRsHeaderKey, jaxRsHeaderValue.toString());
									}
								});
					});
					response.addHeader(key, value);
				});
	}

	/**
	 * 指定ヘッダー名に大文字小文字を区別せず一致する、JAX-RSレスポンスヘッダーをすべて削除します。
	 * <p>
	 * JAX-RSレスポンスへヘッダーを追加すると、Jerseyの書き出し時に同名のServletレスポンスヘッダーを置き換えます。<br>
	 * 削除前に、一致した各JAX-RSヘッダー名を {@code beforeRemoveAction} に渡します。
	 * </p>
	 *
	 * @param jaxRsHeaders JAX-RSのヘッダ
	 * @param headerName 削除するヘッダ名
	 * @param beforeRemoveAction 削除前に実行するアクション。引数には、JAX-RSのヘッダー名が渡されます。
	 */
	private static void removeJaxRsHeader(MultivaluedMap<String, Object> jaxRsHeaders, String headerName, Consumer<String> beforeRemoveAction) {
		var jaxRsHeaderKeys = jaxRsHeaders.keySet()
				.stream()
				.filter(headerName::equalsIgnoreCase)
				.toList();
		if (!jaxRsHeaderKeys.isEmpty()) {
			for (var jaxRsHeaderKey : jaxRsHeaderKeys) {
				beforeRemoveAction.accept(jaxRsHeaderKey);
				jaxRsHeaders.remove(jaxRsHeaderKey);
			}
		}
	}
}

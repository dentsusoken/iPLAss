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
package org.iplass.mtp.impl.auth.authenticate.webauthn.command;

import org.iplass.mtp.auth.AuthContext;
import org.iplass.mtp.command.Command;
import org.iplass.mtp.command.RequestContext;
import org.iplass.mtp.command.annotation.CommandClass;
import org.iplass.mtp.command.annotation.webapi.RestJson;
import org.iplass.mtp.command.annotation.webapi.WebApi;
import org.iplass.mtp.command.annotation.webapi.WebApiTokenCheck;
import org.iplass.mtp.impl.auth.authenticate.token.AuthToken;
import org.iplass.mtp.impl.auth.authenticate.token.AuthTokenService;
import org.iplass.mtp.impl.auth.authenticate.webauthn.WebAuthnApplicationException;
import org.iplass.mtp.impl.auth.authenticate.webauthn.WebAuthnKeyNameValidator;
import org.iplass.mtp.impl.auth.authenticate.webauthn.WebAuthnRuntimeException;
import org.iplass.mtp.impl.auth.authenticate.webauthn.store.CredentialRecordHandler;
import org.iplass.mtp.impl.core.ExecuteContext;
import org.iplass.mtp.spi.ServiceRegistry;
import org.iplass.mtp.tenant.TenantAuthInfo;
import org.iplass.mtp.util.StringUtil;
import org.iplass.mtp.webapi.definition.CacheControlType;
import org.iplass.mtp.webapi.definition.MethodType;
import org.iplass.mtp.webapi.definition.RequestType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.core.MediaType;

/**
 * 登録済みの WebAuthn 認証器（パスキー）のキー名を変更します。
 * 
 * <p>変更できるのは、ログイン中のユーザー自身が登録した認証器のみです。
 * キー名は未指定（空）を許容し、その場合は AAGUID から自動決定される表示名に戻ります。</p>
 */
@WebApi(
		name = KeyNameUpdateCommand.WEBAPI_NAME,
		accepts = { RequestType.REST_JSON },
		methods = MethodType.POST,
		restJson = @RestJson(parameterName = "param"),
		cacheControlType = CacheControlType.NO_CACHE,
		synchronizeOnSession = true,
		tokenCheck = @WebApiTokenCheck(useFixedToken = true),
		responseType = MediaType.APPLICATION_JSON
)
@CommandClass(name = "mtp/webauthn/KeyNameUpdateCommand", displayName = "WebAuthn Key Name Update")
public class KeyNameUpdateCommand implements Command {

	public static final String WEBAPI_NAME = "webauthn/key/update";
	public static final String PARAM_KEY_ID = "keyId";
	public static final String PARAM_KEY_NAME = "keyName";

	static final String STAT_SUCCESS = "ok";

	private static final Logger logger = LoggerFactory.getLogger(KeyNameUpdateCommand.class);

	private AuthTokenService authTokenService = ServiceRegistry.getRegistry()
			.getService(AuthTokenService.class);

	private CredentialRecordHandler crh = (CredentialRecordHandler) authTokenService.getHandler(
			CredentialRecordHandler.TYPE_WEBAUTHN_CREDENTIAL_DEFAULT);

	@Override
	public String execute(RequestContext request) {
		if (!ExecuteContext.getCurrentContext()
				.getCurrentTenant()
				.getTenantConfig(TenantAuthInfo.class)
				.isUseWebAuthn()) {
			throw new WebAuthnRuntimeException("WebAuthn is not enabled");
		}

		AuthContext authContext = AuthContext.getCurrentContext();
		if (!authContext.isAuthenticated()) {
			throw new WebAuthnRuntimeException("not authenticated");
		}

		String keyId = StringUtil.stripToNull(request.getParam(PARAM_KEY_ID));
		if (keyId == null) {
			throw new WebAuthnApplicationException("keyId is required.");
		}

		// キー名は未指定（空）を許容する。その場合は自動名にフォールバックする。
		String keyName = WebAuthnKeyNameValidator.validate(request.getParam(PARAM_KEY_NAME));

		int tenantId = ExecuteContext.getCurrentContext()
				.getClientTenantId();
		AuthToken authToken = crh.getAuthTokenBySeries(tenantId, keyId);
		if (authToken == null || !authContext.getUser()
				.getOid()
				.equals(authToken.getOwnerId())) {
			// 他ユーザーの認証器の存在を推測させないため、存在しない場合と同じメッセージにする
			logger.warn("WebAuthn key name update rejected. tenantId:{}, user:{}, requestedKeyId:{}", tenantId, authContext.getUser()
					.getOid(), keyId);
			throw new WebAuthnApplicationException("credential not found.");
		}

		crh.updateKeyName(authToken, keyName);
		if (logger.isDebugEnabled()) {
			logger.debug("WebAuthn key name updated. user:{}, keyId:{}", authContext.getUser()
					.getOid(), keyId);
		}

		return STAT_SUCCESS;
	}
}

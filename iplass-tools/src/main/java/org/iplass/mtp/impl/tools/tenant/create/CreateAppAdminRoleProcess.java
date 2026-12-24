/*
 * Copyright (C) 2018 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.mtp.impl.tools.tenant.create;

import org.iplass.mtp.ManagerLocator;
import org.iplass.mtp.auth.Group;
import org.iplass.mtp.auth.User;
import org.iplass.mtp.entity.Entity;
import org.iplass.mtp.entity.EntityManager;
import org.iplass.mtp.entity.GenericEntity;
import org.iplass.mtp.entity.definition.EntityDefinitionManager;
import org.iplass.mtp.impl.tools.ToolsResourceBundleUtil;
import org.iplass.mtp.impl.tools.tenant.TenantCreateParameter;
import org.iplass.mtp.impl.tools.tenant.log.LogHandler;

public class CreateAppAdminRoleProcess extends AbstractCreateRoleProcess {

	/**
	 * AppAdminロールを作成し、アクション・エンティティ・WebAPIの各権限を付与する。
	 *
	 * @param param テナント作成パラメーター
	 * @param logHandler ログハンドラー
	 * @return 常に true
	 */
	@Override
	public boolean execute(TenantCreateParameter param, LogHandler logHandler) {

		EntityManager em = ManagerLocator.getInstance()
				.getManager(EntityManager.class);

		Entity role = insertGroupRole("AppAdmin", em);

		insertActionPermission(role, em);

		insertEntityPermission(role, em);

		insertWebApiPermission(role, em);

		logHandler.info(ToolsResourceBundleUtil.resourceString(param.getLoggerLanguage(), "tenant.create.createdAppAdminRole"));

		return true;
	}

	/**
	 * gem/* のアクション権限を作成する。条件式はGemAuthで判定する。
	 *
	 * @param role 対象のロール
	 * @param em エンティティマネージャー
	 */
	private void insertActionPermission(Entity role, EntityManager em) {

		GenericEntity permission = createActionPermission("gem/*", role);
		permission.setValue("conditionExpression", "org.iplass.gem.auth.GemAuth.isPermitAction(action, parameter)");
		em.insert(permission);

	}

	/**
	 * エンティティ権限を作成する。
	 * mtp.auth.* はUser/Groupのみ参照更新可能、それ以外は参照のみ。
	 * mtp.maintenance.* は権限なし。mtp.Information は参照更新可能。
	 *
	 * @param role 対象のロール
	 * @param em エンティティマネージャー
	 */
	private void insertEntityPermission(Entity role, EntityManager em) {

		EntityDefinitionManager edm = ManagerLocator.getInstance()
				.getManager(EntityDefinitionManager.class);

		edm.definitionSummaryList("mtp.auth.", true)
				.forEach(ed -> {
					boolean updatable = User.DEFINITION_NAME.equals(ed.getName())
							|| Group.DEFINITION_NAME.equals(ed.getName());
					GenericEntity authPermission = createEntityPermission(ed.getName(), role, true, updatable, updatable, updatable);
					em.insert(authPermission);
				});

		edm.definitionSummaryList("mtp.maintenance.", true)
				.forEach(ed -> {
					GenericEntity maintenancePermission = createEntityPermission(ed.getName(), role, false, false, false, false);
					em.insert(maintenancePermission);
				});

		Entity permission = createEntityPermission("mtp.Information", role, true, true, true, true);
		em.insert(permission);

	}

	/**
	 * gem/* のWebAPI権限を作成する。条件式はGemAuthで判定する。
	 *
	 * @param role 対象のロール
	 * @param em エンティティマネージャー
	 */
	private void insertWebApiPermission(Entity role, EntityManager em) {

		GenericEntity permission = createWebApiPermission("gem/*", role);
		permission.setValue("conditionExpression", "org.iplass.gem.auth.GemAuth.isPermitWebApi(webApi, parameter)");
		em.insert(permission);

	}

}

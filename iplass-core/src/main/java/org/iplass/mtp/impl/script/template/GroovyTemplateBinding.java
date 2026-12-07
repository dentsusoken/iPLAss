/*
 * Copyright (C) 2011 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.mtp.impl.script.template;

import java.io.Writer;
import java.util.Map;

import org.iplass.mtp.ManagerLocator;
import org.iplass.mtp.auth.AuthContext;
import org.iplass.mtp.entity.EntityManager;
import org.iplass.mtp.entity.definition.EntityDefinitionManager;
import org.iplass.mtp.impl.core.ExecuteContext;

import groovy.lang.Binding;

/**
 * GroovyTemplate用のBinding。
 * デフォルトのバインディングとして以下のものを持つ。<br>
 * out : {@link java.io.Writer}<br>
 * em : {@link org.iplass.mtp.entity.EntityManager}<br>
 * edm : {@link org.iplass.mtp.entity.definition.EntityDefinitionManager}<br>
 * auth : {@link org.iplass.mtp.auth.AuthContext}<br>
 * rc: {@link org.iplass.mtp.runtime.RuntimeContext}
 *
 * @author K.Higuchi
 *
 */
public class GroovyTemplateBinding extends Binding {

	public GroovyTemplateBinding(Writer out) {
		setVariable("out", out);
		ManagerLocator sl = ManagerLocator.getInstance();
		setVariable("em", sl.getManager(EntityManager.class));
		setVariable("edm", sl.getManager(EntityDefinitionManager.class));
		setVariable("auth", AuthContext.getCurrentContext());
		setVariable("rc", new GroovyTemplateRuntimeContext(ExecuteContext.getCurrentContext()));
	}

	public GroovyTemplateBinding(Writer out, Map<String, Object> bindings) {
		this(out);
		if (bindings != null) {
			for (Map.Entry<String, Object> e : bindings.entrySet()) {
				setVariable(e.getKey(), e.getValue());
			}
		}
	}
}

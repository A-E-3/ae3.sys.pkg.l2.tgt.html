package ru.myx.ae3.l2.xhtml;

import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.l2.LayoutDefinitionAbstract;

abstract class XhtmlLayoutDefinition implements LayoutDefinitionAbstract<XhtmlDomTargetContext>, XhtmlContextHandler {
	
	@Override
	public BaseObject onEnter(final XhtmlDomTargetContext target, final BaseObject layout) {
		
		target.dump(this.getClass().getName() + ", onEnter, layout=" + layout.baseGet("layout", BaseObject.UNDEFINED));
		return target.onEnter(target, layout);
	}

	@Override
	public abstract BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout);

	@Override
	public void onLeave(final XhtmlDomTargetContext target) {
		
		target.dump(this.getClass().getName() + ", onLeave");
		target.onLeave(target);
	}

	@Override
	public BaseObject onNest(final XhtmlDomTargetContext target, final BaseObject layout) {
		
		target.dump(this.getClass().getName() + ", onNest, layout=" + layout.baseGet("layout", BaseObject.UNDEFINED));
		return target.onNest(target, layout);
	}
}

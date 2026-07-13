package ru.myx.ae3.l2.html;

import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.l2.LayoutDefinitionAbstract;

abstract class HtmlLayoutDefinition<T extends HtmlDomTargetContext<T>> //
		implements
			LayoutDefinitionAbstract<T>,
			HtmlContextHandler<T> {
	
	@Override
	public BaseObject onEnter(final T target, final BaseObject layout) {
		
		target.dump(this.getClass().getName() + ", onEnter, layout=" + layout.baseGet("layout", BaseObject.UNDEFINED));
		return target.onEnter(target, layout);
	}
	
	@Override
	public abstract BaseObject onExecute(final T context, final BaseObject layout);
	
	@Override
	public void onLeave(final T target) {
		
		target.dump(this.getClass().getName() + ", onLeave");
		target.onLeave(target);
	}
	
	@Override
	public BaseObject onNest(final T target, final BaseObject layout) {
		
		target.dump(this.getClass().getName() + ", onNest, layout=" + layout.baseGet("layout", BaseObject.UNDEFINED));
		return target.onNest(target, layout);
	}
}

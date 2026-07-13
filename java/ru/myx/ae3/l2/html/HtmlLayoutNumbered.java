package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseObject;

class HtmlLayoutNumbered<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutNumbered<?>	INSTANCE	= new HtmlLayoutNumbered<>();
	
	
	private HtmlLayoutNumbered() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		final BaseArray array = layout.baseGet( "elements", BaseObject.UNDEFINED ).baseArray();
		if (array == null) {
			return null;
		}
		context.dump( "setNumbered: " + array.length() );
		final Element block = context.html.createElement( "ol" );
		// block.setAttribute( "style", "padding-left:20px;margin:0 0 0 10px" );
		context.setElement( block );
		context.targetElement = block;
		return context.enterSequence( this, array );
	}
}

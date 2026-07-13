package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseObject;

class HtmlLayoutHtmlTr<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutHtmlTr<?>	INSTANCE	= new HtmlLayoutHtmlTr<>();
	
	
	private HtmlLayoutHtmlTr() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		context.dump( "HTML-TR: execute, layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) );
		final BaseArray array = layout.baseGet( "elements", BaseObject.UNDEFINED ).baseArray();
		if (array == null) {
			return null;
		}
		context.dump( "setTableRow" );
		final Element block = context.html.createElement( "tr" );
		context.targetElement.appendChild( block );
		context.targetElement = block;
		return context.enterSequence( this, array );
	}
}

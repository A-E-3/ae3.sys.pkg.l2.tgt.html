package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;

class HtmlLayoutHtmlTd<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutHtmlTd<?>	INSTANCE	= new HtmlLayoutHtmlTd<>();
	
	
	private HtmlLayoutHtmlTd() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		final BaseObject content = layout.baseGet( "content", BaseObject.UNDEFINED );
		context.dump( "HTML-TD: execute, layout="
				+ layout.baseGet( "layout", BaseObject.UNDEFINED )
				+ ", content="
				+ content
				+ ", elements="
				+ layout.baseGet( "elements", BaseObject.UNDEFINED ) );
		final Element block = context.html.createElement( "td" );
		final String valign = Base.getString( layout, "valign", "" ).trim();
		if (valign.length() > 0) {
			block.setAttribute( "valign", valign );
		}
		context.targetElement.appendChild( block );
		context.targetElement = block;
		return context.enterContent( this, content );
	}
}

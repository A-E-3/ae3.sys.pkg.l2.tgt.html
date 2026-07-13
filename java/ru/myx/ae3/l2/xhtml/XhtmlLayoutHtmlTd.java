package ru.myx.ae3.l2.xhtml;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;

class XhtmlLayoutHtmlTd extends XhtmlLayoutDefinition {
	
	public static final XhtmlLayoutHtmlTd	INSTANCE	= new XhtmlLayoutHtmlTd();
	
	private XhtmlLayoutHtmlTd() {
		//
	}
	
	@Override
	public BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout) {
		context.dump( "HTML-TD: execute, layout="
				+ layout.baseGet( "layout", BaseObject.UNDEFINED )
				+ ", content="
				+ layout.baseGet( "content", BaseObject.UNDEFINED )
				+ ", elements="
				+ layout.baseGet( "elements", BaseObject.UNDEFINED ) );
		final BaseObject content = layout.baseGet( "content", BaseObject.UNDEFINED );
		context.dump( "setTableCell: " + (content.baseIsPrimitive()
				? "content=" + content
				: "layout=" + content.baseGet( "layout", BaseObject.UNDEFINED )) );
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

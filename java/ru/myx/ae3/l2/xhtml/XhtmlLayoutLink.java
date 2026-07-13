package ru.myx.ae3.l2.xhtml;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;

class XhtmlLayoutLink extends XhtmlLayoutDefinition {
	
	public static final XhtmlLayoutLink	INSTANCE	= new XhtmlLayoutLink();
	
	private XhtmlLayoutLink() {
		//
	}
	
	@Override
	public BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout) {
		final String url = Base.getString( layout, "href", "" ).trim();
		if (url.length() == 0) {
			return layout;
		}
		final Element link = context.html.createElement( "a" );
		link.setAttribute( "href", url );
		final String title = Base.getString( layout, "title", url );
		link.appendChild( context.html.createTextNode( title ) );
		return context.setElement( link );
	}
}

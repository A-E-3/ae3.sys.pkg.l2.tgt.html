package ru.myx.ae3.l2.xhtml;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;

class XhtmlLayoutTitle extends XhtmlLayoutDefinition {
	
	public static final XhtmlLayoutTitle	INSTANCE	= new XhtmlLayoutTitle();
	
	private XhtmlLayoutTitle() {
		//
	}
	
	@Override
	public BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout) {
		final BaseObject content = layout.baseGet( "content", BaseObject.UNDEFINED );
		final String cssClass = Base.getString( layout, "cssClass", "" ).trim();
		context.dump( "TITLE: layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) + ", content=" + content );
		/**
		 * element based on current rendering zoom:
		 * 
		 * 'document' : h1
		 * 
		 * 'compact' : b
		 * 
		 */
		final Element block = context.html.createElement( "h1" );
		if (cssClass.length() != 0) {
			block.setAttribute( "class", cssClass );
		}
		
		context.targetElement.appendChild( block );
		context.targetElement = block;
		
		return context.enterContent( this, content );
	}
}

package ru.myx.ae3.l2.xhtml;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseObject;

class XhtmlLayoutSequence extends XhtmlLayoutDefinition {
	
	public static final XhtmlLayoutSequence	INSTANCE	= new XhtmlLayoutSequence();
	
	private XhtmlLayoutSequence() {
		//
	}
	
	@Override
	public BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout) {
		final BaseArray array = layout.baseGet( "elements", BaseObject.UNDEFINED ).baseArray();
		if (array == null) {
			return null;
		}
		context.dump( "setSequence: " + array.length() );
		final Element block = context.html.createElement( "div" );
		
		final String cssClass = Base.getString( layout, "cssClass", "" ).trim();
		if (cssClass.length() != 0) {
			block.setAttribute( "class", cssClass );
		}
		
		context.setElement( block );
		context.targetElement = block;
		return context.enterSequence( context, array );
	}
}

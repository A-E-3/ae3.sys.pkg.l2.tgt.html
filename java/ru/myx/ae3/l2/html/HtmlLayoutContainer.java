package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;

class HtmlLayoutContainer<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutContainer<?>	INSTANCE	= new HtmlLayoutContainer<>();
	
	
	private HtmlLayoutContainer() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		final String cssClass = Base.getString( layout, "cssClass", "" ).trim();
		if (cssClass.length() == 0) {
			context.dump( "CONTAINER: unhandled container type - passing through" );
			return layout;
		}
		
		final BaseObject content = layout.baseGet( "content", BaseObject.UNDEFINED );
		context.dump( "CONTAINER: layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) + ", content=" + content );
		final Element block = context.html.createElement( "div" );
		block.setAttribute( "class", cssClass );
		
		context.targetElement.appendChild( block );
		context.targetElement = block;
		
		return context.enterContent( this, content );
	}
}

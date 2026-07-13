package ru.myx.ae3.l2.html;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseList;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.base.BaseProperty;

class HtmlLayoutGrid<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutGrid<?>	INSTANCE	= new HtmlLayoutGrid<>();
	
	
	private HtmlLayoutGrid() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		context.dump( "SEQUENCE-GRID: execute, layout=" + layout.baseGet( "layout", BaseObject.UNDEFINED ) );
		final long width = Base.getLong( layout, "width", 0 );
		if (width <= 0 || width > 256) {
			return null;
		}
		final BaseArray array = layout.baseGet( "elements", BaseObject.UNDEFINED ).baseArray();
		if (array == null) {
			return null;
		}
		final int length = array.length();
		if (length == 0) {
			return null;
		}
		context.dump( "setSequenceGrid: width=" + width + ", elementCount=" + length );
		final Element block = context.html.createElement( "table" );
		block.setAttribute( "width", "100%" );
		block.setAttribute( "cellpadding", "0" );
		block.setAttribute( "cellspacing", "0" );
		if (Base.getBoolean( layout, "border", false )) {
			block.setAttribute( "border", "1" );
		}
		{
			final int percent = (int) Math.floor( 100.0 / width );
			for (int i = (int) width - 1; i > 0; --i) {
				final Element col = context.html.createElement( "col" );
				col.setAttribute( "width", percent + "%" );
				block.appendChild( col );
			}
			{
				final Element col = context.html.createElement( "col" );
				col.setAttribute( "width", 100 - percent * (width - 1) + "%" );
				block.appendChild( col );
			}
		}
		// block.setAttribute( "style", "padding-left:10px" );
		context.setElement( block );
		context.targetElement = block;
		
		final BaseList<Object> replacement = BaseObject.createArray();
		{
			long l = width + 1;
			BaseList<Object> cells = BaseObject.createArray();
			for (int i = 0;; ++i) {
				if (--l == 0 || i == length) {
					final BaseObject row = BaseObject.createObject();
					row.baseDefine( "layout", "html-tr", BaseProperty.ATTRS_MASK_WEN );
					row.baseDefine( "elements", cells, BaseProperty.ATTRS_MASK_WEN );
					replacement.baseDefaultPush( row );
					if (i == length) {
						break;
					}
					l = width;
					cells = BaseObject.createArray();
				}
				final BaseObject element = array.baseGet( i, BaseObject.UNDEFINED );
				final BaseObject cell = BaseObject.createObject();
				cell.baseDefine( "layout", "html-td", BaseProperty.ATTRS_MASK_WEN );
				cell.baseDefine( "valign", "top", BaseProperty.ATTRS_MASK_WEN );
				cell.baseDefine( "content", element, BaseProperty.ATTRS_MASK_WEN );
				cells.baseDefaultPush( cell );
			}
		}
		return context.enterSequence( this, replacement );
	}
}
